#!/bin/bash
# Execute this script to insert all 54 stations into the database
# Usage: ./insert_stations.sh

echo "================================"
echo "Train Parcel Advisor SL - Stations"
echo "================================"
echo ""
echo "Inserting 54 stations from Colombo to Badulla..."
echo ""

# Method 1: Direct MySQL command (Most reliable)
mysql -h localhost -u root -p train_parcel_advisor_sl < INSERT_STATIONS_CALCULATED.sql

if [ $? -eq 0 ]; then
    echo ""
    echo "✓ Stations inserted successfully!"
    echo ""
    echo "Verifying insertion..."
    mysql -h localhost -u root -p train_parcel_advisor_sl -e "SELECT COUNT(*) as total_stations FROM destination;"
    echo ""
    echo "Sample stations:"
    mysql -h localhost -u root -p train_parcel_advisor_sl -e "SELECT code, name, distance_multiplier FROM destination WHERE code IN ('FOT', 'PDA', 'BAD');"
else
    echo ""
    echo "✗ Error inserting stations. Please check:"
    echo "  1. MySQL is running"
    echo "  2. Database exists: train_parcel_advisor_sl"
    echo "  3. User credentials: root / root"
    echo "  4. File exists: INSERT_STATIONS_CALCULATED.sql"
fi

echo ""
echo "Done!"

