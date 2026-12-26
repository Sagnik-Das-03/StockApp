<img src="screenshots/icon.webp" width="96" alt="App icon" />

# Stocks

An Android app for looking up US stocks and their recent prices, written in Kotlin and Jetpack Compose.

## Demo

<p>
  <img src="screenshots/demo.webp" width="200" alt="Demo of the app" />
  <img src="screenshots/1.webp" width="200" alt="Searching for a company" />
  <img src="screenshots/2.webp" width="200" alt="Three months of Apple's price" />
</p>

## Features

- Search US-listed companies and funds by name or symbol
- See the latest closing price and how it changed
- Price chart for the last week, month or three months
- Open, high, low and volume for the latest day
- The company list is saved on the phone, so search works offline

## Built with

- Jetpack Compose
- Retrofit for the data, and Room to save the company list
- Hilt for dependency injection
- Compose Destinations for navigation
- Unit tests for reading the company list and the prices

Data comes from [Alpha Vantage](https://www.alphavantage.co/).

## Run it

1. Clone the repo and open it in Android Studio.
2. Get a free key from [Alpha Vantage](https://www.alphavantage.co/support/#api-key).
3. Add it to `local.properties` in the project folder. Git ignores this file, so the key stays on your computer:

   ```properties
   ALPHA_VANTAGE_KEY=your_key
   ```

4. Run it on a phone or emulator with Android 5.0 or newer.

The free key allows 25 lookups a day. Prices are updated after each trading day.
