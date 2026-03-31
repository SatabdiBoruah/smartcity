# Smart City Dashboard

This repository contains a Java application that simulates and manages smart-city sensor data. It starts a background simulator that periodically updates sensor readings in MySQL, then exposes a lightweight HTTP server for a dashboard and JSON APIs.

## What it does

- Starts an embedded web server on `http://localhost:8080`
- Serves a dashboard page from `Smartcity.html` if that file exists in the project root
- Exposes JSON endpoints for sensor GeoJSON and summary stats
- Saves and deletes sensors in MySQL
- Generates `city_map.geojson` from the current database contents

## Project structure

- `Main.java` - application entry point
- `util/CityWebServer.java` - embedded HTTP server and API routes
- `util/DBConnection.java` - MySQL connection helper
- `util/GeoExporter.java` - exports sensor data to GeoJSON
- `dao/SensorDAO.java` - database operations for sensors
- `model/` - domain objects such as `SmartDevice`, `TrafficSensor`, `PollutionSensor`, `Point`, and `District`

## Prerequisites

- Java 11 or newer
- MySQL server
- A database named `smart_city_db`
- A MySQL JDBC driver available either on the classpath or as `mysql-connector-j-9.6.0.jar` in the project root or `lib/`

> The current `DBConnection` class is configured for `root/root` on `jdbc:mysql://localhost:3306/smart_city_db`. Update those values if your local setup differs.

## Database expectations

The application expects a `sensors` table with at least these columns:

- `id`
- `sensor_type`
- `location` stored as a spatial point
- `battery`
- `reading`

The code uses MySQL spatial functions such as `ST_GeomFromText`, `ST_X`, and `ST_Y`, so the database should support spatial columns and functions.

## Build and run

Compile the sources from the repository root:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
$sources = Get-ChildItem -Recurse -Filter *.java | ForEach-Object FullName
javac -d out $sources
```

Run the application:

```bash
java -cp out Main
```

If you use the MySQL connector JAR locally, add it to the classpath as well:

```bash
java -cp "out;mysql-connector-j-9.6.0.jar" Main
```

## API endpoints

### `GET /`

Serves `Smartcity.html` from the project root.

### `GET /api/sensors`

Exports the current sensor records to `city_map.geojson` and returns that file as JSON.

### `GET /api/stats`

Returns basic sensor analytics as JSON:

- total sensors
- average reading
- number of alerts where reading is above 100

### `POST /api/add`

Adds or updates a sensor. Expected JSON payload:

```json
{
  "id": "sensor-1",
  "type": "traffic",
  "lat": 12.34,
  "lon": 56.78,
  "reading": 42
}
```

### `POST /api/delete`

Deletes a sensor by ID. Send the sensor ID in the request body.

## Runtime notes

- The simulator in `Main.java` updates all sensor readings every 5 seconds.
- `city_map.geojson` is generated on demand and does not need to be committed.
- If `Smartcity.html` is missing, the root route returns `404`.

## Troubleshooting

- If the app cannot connect to MySQL, verify the database name, host, credentials, and JDBC driver location.
- If the dashboard route fails, confirm that `Smartcity.html` exists in the project root.
- If spatial queries fail, ensure the `location` column is defined as a spatial point type and that MySQL spatial support is enabled.
