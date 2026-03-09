import pandas as pd
import numpy as np
import joblib
import os
from sklearn.ensemble import RandomForestRegressor, GradientBoostingRegressor
from sklearn.preprocessing import LabelEncoder
from sklearn.model_selection import train_test_split
from sklearn.metrics import mean_absolute_error, r2_score
from data_processor import DataProcessor

class ModelTrainer:
    def __init__(self, processed_df: pd.DataFrame):
        self.df = processed_df
        self.le_type = LabelEncoder()
        self.duration_model = RandomForestRegressor(n_estimators=200, random_state=42, n_jobs=-1)
        self.weather_model = GradientBoostingRegressor(n_estimators=200, learning_rate=0.05, max_depth=4, random_state=42)
        self.model_dir = "d:/Personal/ICBT/Final Project/Project/Backend/TrainParcelAdvisorSL/ml/models"
        os.makedirs(self.model_dir, exist_ok=True)

    def prepare_data(self):
        self.df['train_type_encoded'] = self.le_type.fit_transform(self.df['train_type'])
        
    def train_duration_model(self):
        print("Training Duration Model (Random Forest)...")
        X = self.df[['distance_km', 'train_type_encoded', 'base_duration_min']]
        y = self.df['actual_duration_min']
        
        X_train, X_test, y_train, y_test = train_test_split(X, y, test_size=0.2, random_state=42)
        self.duration_model.fit(X_train, y_train)
        
        preds = self.duration_model.predict(X_test)
        mae = mean_absolute_error(y_test, preds)
        r2 = r2_score(y_test, preds)
        print(f"Duration Model - MAE: {mae:.2f} min, R2: {r2:.2f}")
        
    def train_weather_model(self):
        print("Training Weather Impact Model (Gradient Boosting)...")
        X = self.df[['weather_code', 'temperature_c', 'precipitation_mm', 'train_type_encoded', 'distance_km']]
        y = self.df['delay_min']
        
        X_train, X_test, y_train, y_test = train_test_split(X, y, test_size=0.2, random_state=42)
        self.weather_model.fit(X_train, y_train)
        
        preds = self.weather_model.predict(X_test)
        mae = mean_absolute_error(y_test, preds)
        r2 = r2_score(y_test, preds)
        print(f"Weather Model - MAE: {mae:.2f} min, R2: {r2:.2f}")

    def save_models(self):
        joblib.dump(self.duration_model, os.path.join(self.model_dir, "duration_model.joblib"))
        joblib.dump(self.weather_model, os.path.join(self.model_dir, "weather_model.joblib"))
        joblib.dump(self.le_type, os.path.join(self.model_dir, "type_encoder.joblib"))
        print(f"Models saved to {self.model_dir}")

if __name__ == "__main__":
    STATIONS_PATH = r"D:\Personal\ICBT\Final Project\Resources\projects\DigitalParcelAI\src\data\stations.csv"
    HISTORICAL_PATH = r"D:\Personal\ICBT\Final Project\Resources\projects\DigitalParcelAI\src\data\historical_deliveries.json"
    
    print("Loading and processing data...")
    processor = DataProcessor(STATIONS_PATH, HISTORICAL_PATH)
    # Using a larger limit for actual training, but keeping it manageable for demo
    df = processor.process_data(limit=10000) 
    
    trainer = ModelTrainer(df)
    trainer.prepare_data()
    trainer.train_duration_model()
    trainer.train_weather_model()
    trainer.save_models()
