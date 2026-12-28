# HillySafe

A flash flood and landslide risk awareness prototype for hillside communities. The interface is HTML, CSS and JavaScript, and a small Java server provides demo API endpoints.

> **Demo only.** All readings are simulated. Do not use this project for emergency decisions.

## Requirements

- Java (JDK) 21 or newer. Check with `java -version`.
- A web browser.

## Download

Click **Code → Download ZIP** on this page and unzip it, or use Git:

```sh
git clone https://github.com/MoneshTechX/HillySafe.git
cd HillySafe
```

## Run

**Windows:** double-click `run.bat`.

**Linux or macOS:** open a terminal in the project folder and run:

```sh
bash run.sh
```

Then open <http://localhost:8080>. Keep the terminal window open while using the site. Press `Ctrl+C` to stop it.

## Project structure

```
HillySafe/
├── backend/
│   └── HillySafeServer.java   Java server and demo API
├── index.html                 Web page
├── app.js                     Interface logic
├── styles.css                 Styling
├── run.bat                    Start on Windows
└── run.sh                     Start on Linux or macOS
```

## Demo API

| Endpoint | Description |
| --- | --- |
| `GET /api/status` | Reports that no live sensors are connected |
| `GET /api/readings` | Returns simulated readings |
| `POST /api/risk` | Takes `rainfall`, `soilMoisture` and `waterLevel` (0 to 100) and returns a demo score |

## Troubleshooting

- **`java` is not recognized:** install JDK 21 or newer, then open a new terminal.
- **Port 8080 is in use:** set another port. Linux or macOS: `PORT=9090 bash run.sh`. Windows Command Prompt: `set PORT=9090` then `run.bat`.
