import pandas as pd
import numpy as np
import joblib
import os
import networkx as nx
from typing import List, Dict, Tuple
from data_processor import NAMED_TRAINS, TYPE_SPEED_KMH, DataProcessor

class TrainPredictor:
    def __init__(self, stations_csv: str):
        self.stations_df = pd.read_csv(stations_csv)
        self.station_name_map = dict(zip(self.stations_df["station_id"], self.stations_df["station_name"]))
        self.dist_map = dict(zip(self.stations_df["station_id"], self.stations_df["distance"]))
        self.G = self._build_graph()
        
        self.model_dir = "d:/Personal/ICBT/Final Project/Project/Backend/TrainParcelAdvisorSL/ml/models"
        self.duration_model = joblib.load(os.path.join(self.model_dir, "duration_model.joblib"))
        self.weather_model = joblib.load(os.path.join(self.model_dir, "weather_model.joblib"))
        self.le_type = joblib.load(os.path.join(self.model_dir, "type_encoder.joblib"))

    def _build_graph(self) -> nx.Graph:
        G = nx.Graph()
        for _, row in self.stations_df.iterrows():
            sid = row["station_id"]
            G.add_node(sid, name=row["station_name"])
            try:
                # Handle connection strings
                connections = row["connections"].split(',') if isinstance(row["connections"], str) else []
                for nbr in connections:
                    nbr = nbr.strip()
                    if nbr and nbr in self.dist_map:
                        weight = abs(self.dist_map[sid] - self.dist_map[nbr])
                        G.add_edge(sid, nbr, weight=weight)
            except Exception:
                pass
        return G

    def bfs_shortest_path(self, start: str, end: str) -> List[str]:
        """Breadth-First Search for shortest path (fewest hops)."""
        try:
            return nx.shortest_path(self.G, source=start, target=end)
        except nx.NetworkXNoPath:
            return []

    def recommend(self, origin: str, dest: str, weather_data: Dict) -> List[Dict]:
        path = self.bfs_shortest_path(origin, dest)
        if not path:
            return []

        distance_km = abs(self.dist_map.get(dest, 0) - self.dist_map.get(origin, 0))
        
        # Filter eligible trains
        eligible_codes = []
        for code, info in NAMED_TRAINS.items():
            stops = info["stops"]
            if origin in stops and dest in stops:
                if stops.index(origin) < stops.index(dest):
                    eligible_codes.append(code)

        results = []
        for code in eligible_codes:
            info = NAMED_TRAINS[code]
            train_type_enc = self.le_type.transform([info["type"]])[0]
            
            # Predict base duration
            base_duration = (distance_km / TYPE_SPEED_KMH[info["type"]]) * 60
            pred_duration = self.duration_model.predict([[distance_km, train_type_enc, base_duration]])[0]
            
            # Predict weather impact
            weather_code = weather_data.get("weather_code", 0)
            temp = weather_data.get("temperature", 25)
            precip = weather_data.get("precipitation", 0)
            
            weather_delay = self.weather_model.predict([[weather_code, temp, precip, train_type_enc, distance_km]])[0]
            
            total_duration = pred_duration + weather_delay
            
            # Scoring (lower is better, but here we rank them)
            # Heuristic: faster is better, certain types preferred
            type_bonus = {"Express": 0, "Intercity": 5, "Special": 3, "Night Mail": 20, "Local": 15}
            score = total_duration + type_bonus.get(info["type"], 10)
            
            results.append({
                "train_name": info["name"],
                "train_type": info["type"],
                "train_code": code,
                "departs": info["departs"],
                "distance_km": round(distance_km, 2),
                "predicted_duration_min": round(pred_duration, 1),
                "weather_delay_min": round(weather_delay, 1),
                "total_duration_min": round(total_duration, 1),
                "score": score,
                "output_format": f"{info['name'] if info['name'] not in ['Local', 'Intercity', 'Night Mail', 'Special', 'Express'] else ''}-{info['type']}-{code}-{info['departs']}".lstrip('-')
            })

        results.sort(key=lambda x: x["score"])
        return results

if __name__ == "__main__":
    STATIONS_PATH = r"D:\Personal\ICBT\Final Project\Resources\projects\DigitalParcelAI\src\data\stations.csv"
    predictor = TrainPredictor(STATIONS_PATH)
    
    # Sample Test
    origin = "FOT"
    dest = "BAD"
    weather = {"weather_code": 1, "temperature": 28, "precipitation": 12} # Rain
    
    recs = predictor.recommend(origin, dest, weather)
    print(f"\nRecommendations for {origin} -> {dest}:")
    for r in recs[:3]:
        print(f"  {r['output_format']} | Total Time: {r['total_duration_min']} min")
