import pandas as pd
import json
import os
import ast
import numpy as np
from typing import List, Dict, Optional

# NAMED_TRAINS metadata from prototype
NAMED_TRAINS = {
    1001: {"name": "Ruhunu Kumari",   "type": "Express",   "departs": "06:30", "stops": ["FOT","MDA","RGM","GPH","PLG","KMA","PDA","GEY","GPL","NWP","WLA","HTN","TKL","NOA","HPT","BDA","ELL","BAD"]},
    1002: {"name": "Podi Menike",     "type": "Express",   "departs": "09:45", "stops": ["FOT","MDA","RGM","GPH","PLG","PDA","GEY","GPL","NWP","WLA","HTN","NOA","HPT","BDA","ELL","BAD"]},
    1003: {"name": "Udarata Menike",  "type": "Intercity", "departs": "08:15", "stops": ["FOT","MDA","RGM","GPH","VGD","PLG","KMA","PDA","GEY","GPL","NWP","WLA","HTN","TKL","NOA","BDA","ELL","BAD"]},
    1004: {"name": "Intercity",       "type": "Intercity", "departs": "07:00", "stops": ["FOT","MDA","KLA","RGM","GPH","VGD","MIG","APS","ALW","PLG","RBK","KMA","IKT","BNA","KGW","PLT","PDA"]},
    1005: {"name": "Night Mail",      "type": "Night Mail","departs": "22:00", "stops": ["FOT","MDA","DAG","KLA","WSL","HUN","EDM","RGM","GAN","GPH","VGD","MIG","APS","ALW","PLG","RBK","KMA","IKT","BNA","KGW","PLT","PDA","GEY","GPL","ULP","NWP","INO","GBD","WLA","IWL","RZL","HTN","KGA","TKL","WTG","GWN","RDL","NOA","PKP","ABL","PPL","OHA","IGH","HPT","DLA","BDA","KNM","HLO","KEL","ELL","DDR","UDW","HEA","BAD"]},
    1006: {"name": "Local",           "type": "Local",     "departs": "05:40", "stops": ["FOT","MDA","DAG","KLA","WSL","HUN","EDM","RGM","GAN","GPH","VGD","MIG","APS","ALW","PLG"]},
    1007: {"name": "Local",           "type": "Local",     "departs": "10:20", "stops": ["FOT","MDA","DAG","KLA","WSL","HUN","EDM","RGM","GAN","GPH","VGD","MIG","APS","ALW","PLG","RBK","KMA","IKT","BNA","KGW","PLT","PDA","GEY","GPL","ULP","NWP","INO","GBD","WLA"]},
    1008: {"name": "Local",           "type": "Local",     "departs": "14:35", "stops": ["FOT","MDA","DAG","KLA","WSL","HUN","EDM","RGM"]},
    1009: {"name": "Expo Rail",       "type": "Special",   "departs": "07:30", "stops": ["FOT","MDA","RGM","GPH","VGD","PLG","PDA","BAD"]},
    1010: {"name": "Denuwara Menike", "type": "Express",   "departs": "15:35", "stops": ["FOT","MDA","RGM","GPH","PLG","PDA","GEY","GPL","NWP","WLA","HTN","TKL","NOA","HPT","BDA","ELL","BAD"]},
}

TYPE_SPEED_KMH = {
    "Express":   70,
    "Intercity": 65,
    "Night Mail": 45,
    "Local":     40,
    "Special":   75,
}

class DataProcessor:
    def __init__(self, stations_csv: str, historical_json: str):
        self.stations_df = pd.read_csv(stations_csv)
        self.historical_json = historical_json
        self.dist_map = dict(zip(self.stations_df["station_id"], self.stations_df["distance"]))
        
    def map_journey_to_train(self, start_id: str, end_id: str, visited_stations: List[str]) -> Optional[Dict]:
        """Identifies which train could have performed this journey."""
        visited_set = set(visited_stations)
        eligible = []
        for code, info in NAMED_TRAINS.items():
            stops = info["stops"]
            if start_id in stops and end_id in stops:
                start_idx = stops.index(start_id)
                end_idx = stops.index(end_id)
                if start_idx < end_idx:
                    # Check how many of the historical visited stations match this train's stops
                    train_stops_subset = set(stops[start_idx : end_idx + 1])
                    if visited_set.issubset(train_stops_subset):
                        # Calculate a match score or just pick the first one
                        eligible.append({"code": code, **info})
        
        if not eligible:
            return None
        
        # Prefer faster trains or specific types if multiple match
        eligible.sort(key=lambda x: TYPE_SPEED_KMH.get(x["type"], 0), reverse=True)
        return eligible[0]

    def process_data(self, limit: int = 10000) -> pd.DataFrame:
        """Processes historical JSON into a structured DataFrame for training."""
        with open(self.historical_json, 'r') as f:
            data = json.load(f)
        
        processed_records = []
        count = 0
        for journey in data:
            if count >= limit:
                break
            
            start_station = journey.get("start_station")
            end_station = journey.get("end_station")
            historical_stations = [s.get("station_id") for s in journey.get("stations", [])]
            
            # Map to train type
            train_info = self.map_journey_to_train(start_station, end_station, historical_stations)
            if not train_info:
                continue
            
            distance_km = abs(self.dist_map.get(end_station, 0) - self.dist_map.get(start_station, 0))
            if distance_km == 0: continue

            base_duration_min = (distance_km / TYPE_SPEED_KMH[train_info["type"]]) * 60
            actual_duration_min = journey.get("actual_travel_time_hours", 0) * 60
            
            weather = journey.get("weather", {})
            weather_condition = weather.get("weather_condition", "Clear")
            
            # Simple weather encoding for synthetic alignment
            weather_map = {"Clear": 0, "Partly Cloudy": 0, "Cloudy": 1, "Light Rain": 1, 
                           "Moderate Rain": 1, "Heavy Rain": 2, "Thunderstorm": 2}
            weather_code = weather_map.get(weather_condition, 0)
            
            processed_records.append({
                "train_code": train_info["code"],
                "train_type": train_info["type"],
                "distance_km": distance_km,
                "weather_code": weather_code,
                "temperature_c": weather.get("temperature", 25),
                "precipitation_mm": weather.get("precipitation", 0),
                "base_duration_min": base_duration_min,
                "actual_duration_min": actual_duration_min,
                "delay_min": actual_duration_min - base_duration_min
            })
            count += 1
            
        return pd.DataFrame(processed_records)

if __name__ == "__main__":
    STATIONS_PATH = r"D:\Personal\ICBT\Final Project\Resources\projects\DigitalParcelAI\src\data\stations.csv"
    HISTORICAL_PATH = r"D:\Personal\ICBT\Final Project\Resources\projects\DigitalParcelAI\src\data\historical_deliveries.json"
    
    processor = DataProcessor(STATIONS_PATH, HISTORICAL_PATH)
    df = processor.process_data(limit=1000) # Fast test
    print(f"Processed {len(df)} records.")
    print(df.head())
    
    # Save a sample for inspection
    df.to_csv("d:/Personal/ICBT/Final Project/Project/Backend/TrainParcelAdvisorSL/ml/processed_sample.csv", index=False)
