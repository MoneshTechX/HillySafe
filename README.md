# HillySafe

Responsive flash flood and landslide risk awareness prototype. The frontend uses HTML, CSS and vanilla JavaScript. The backend is a lightweight Java 21 HTTP server with demo API endpoints.

## Run locally

On Windows, double click `run.bat`. On Linux or macOS, run:

```sh
./run.sh
```

The server prints its address and listens on port `8080`. Open <http://localhost:8080> in a browser. Keep the run window open while using the website. Java 21 or newer is required. Set `PORT` to choose another port when launching from a terminal.

## Demo endpoints

- `GET /api/status` reports that live sensors are not connected.
- `GET /api/readings` returns simulated historical readings.
- `POST /api/risk` accepts JSON with numeric `rainfall`, `soilMoisture` and `waterLevel` values (each from 0 to 100) and returns an explicitly unvalidated demonstration score.

The risk thresholds and readings are illustrative only. Do not use this project to make emergency decisions. Configure verified local emergency contacts, official sources and validated models before any real deployment.
