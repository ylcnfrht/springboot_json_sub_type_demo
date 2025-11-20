# Blockchain Fee Service

Java 17 / Spring Boot demo showing how to return polymorphic JSON responses for different blockchain fee structures via a single endpoint.

## Features

- JSON subtype hierarchy (`BlockchainFee` base class + `EthereumFee` / `BitcoinFee` subclasses).
- `GET /getFee?blockchain=ETH|BTC` endpoint that calls real GetBlock RPC APIs (Ethereum `eth_feeHistory`, Bitcoin `estimatesmartfee`) and returns the subtype matching the requested chain.
- Maven build with `spring-boot-starter-web` and Jackson.

## Prerequisites

- Java 17+
- Maven Wrapper included (`./mvnw`)
- GetBlock RPC tokens for Ethereum and Bitcoin.

## Local Setup

1. Export the RPC URLs (token included) before running the app:

   ```bash
   export ETHEREUM_RPC_URL="https://go.getblock.us/<eth_token>"
   export BITCOIN_RPC_URL="https://go.getblock.io/<btc_token>"
   ./mvnw spring-boot:run
   ```

   Windows PowerShell:

   ```powershell
   $env:ETHEREUM_RPC_URL="https://go.getblock.us/<eth_token>"
   $env:BITCOIN_RPC_URL="https://go.getblock.io/<btc_token>"
   ./mvnw spring-boot:run
   ```

2. Hit the endpoint:
   - `GET http://localhost:8080/getFee?blockchain=ETH`
   - `GET http://localhost:8080/getFee?blockchain=BTC`

Response examples:

```json
{
  "blockchain": "ETH",
  "gasPrice": 0.029798,
  "baseFee": 0.943867
}
```

```json
{
  "blockchain": "BTC",
  "feeRate": 9.0e-6,
  "targetBlocks": 6
}
```

## Author

- ylcnfrht
