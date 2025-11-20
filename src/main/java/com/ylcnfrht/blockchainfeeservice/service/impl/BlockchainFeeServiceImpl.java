package com.ylcnfrht.blockchainfeeservice.service.impl;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.ylcnfrht.blockchainfeeservice.model.BitcoinFee;
import com.ylcnfrht.blockchainfeeservice.model.BlockchainFee;
import com.ylcnfrht.blockchainfeeservice.model.EthereumFee;
import com.ylcnfrht.blockchainfeeservice.service.BlockchainFeeService;
import com.ylcnfrht.blockchainfeeservice.rpc.bitcoin.BitcoinFeeRequest;
import com.ylcnfrht.blockchainfeeservice.rpc.bitcoin.BitcoinFeeResponse;
import com.ylcnfrht.blockchainfeeservice.rpc.bitcoin.BitcoinFeeResponse.BitcoinFeeResult;
import com.ylcnfrht.blockchainfeeservice.rpc.eth.EthFeeHistoryRequest;
import com.ylcnfrht.blockchainfeeservice.rpc.eth.EthFeeHistoryResponse;
import com.ylcnfrht.blockchainfeeservice.rpc.eth.EthFeeHistoryResponse.EthFeeHistoryResult;

@Service
public class BlockchainFeeServiceImpl implements BlockchainFeeService {

  private final RestTemplate restTemplate;
  private final String ethereumRpcUrl;
  private final String bitcoinRpcUrl;

  public BlockchainFeeServiceImpl(RestTemplateBuilder restTemplateBuilder,
      @Value("${eth.rpc.url}") String ethereumRpcUrl,
      @Value("${btc.rpc.url}") String bitcoinRpcUrl) {

    this.restTemplate = restTemplateBuilder.build();
    this.ethereumRpcUrl = ethereumRpcUrl;
    this.bitcoinRpcUrl = bitcoinRpcUrl;
  }

  @Override
  public BlockchainFee getFee(String blockchain) {
    if (blockchain == null || blockchain.isBlank()) {
      throw new IllegalArgumentException("blockchain parameter is required");
    }

    return switch (blockchain.trim().toUpperCase()) {
      case "ETH" -> fetchEthereumFee();
      case "BTC" -> fetchBitcoinFee();
      default -> throw new IllegalArgumentException("Unsupported blockchain: " + blockchain);
    };
  }

  private EthereumFee fetchEthereumFee() {
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);

    List<Object> params = List.of(1, "latest", List.of(20, 60, 73));
    EthFeeHistoryRequest payload = new EthFeeHistoryRequest("2.0", "eth_feeHistory", params, "getblock.io");

    try {
      EthFeeHistoryResponse response = restTemplate.postForObject(
          ethereumRpcUrl,
          new HttpEntity<>(payload, headers),
          EthFeeHistoryResponse.class);

      EthFeeHistoryResult result = Optional.ofNullable(response)
          .map(EthFeeHistoryResponse::result)
          .orElseThrow(() -> new IllegalStateException("Missing result in Ethereum fee response"));

      List<String> baseFees = Optional.ofNullable(result.baseFeePerGas())
          .filter(list -> !list.isEmpty())
          .orElseThrow(() -> new IllegalStateException("baseFeePerGas array is empty"));
      String latestBaseFeeHex = baseFees.get(baseFees.size() - 1);

      double baseFeeGwei = weiHexToGwei(latestBaseFeeHex);

      double rewardGwei = (result.reward() != null && !result.reward().isEmpty() && !result.reward().get(0).isEmpty())
          ? weiHexToGwei(result.reward().get(0).get(0))
          : baseFeeGwei;

      return new EthereumFee(round(rewardGwei), round(baseFeeGwei));
    } catch (RestClientException ex) {
      throw new IllegalStateException("Failed to fetch Ethereum fee info", ex);
    }
  }

  private BitcoinFee fetchBitcoinFee() {
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);

    BitcoinFeeRequest payload = new BitcoinFeeRequest("2.0", "estimatesmartfee", List.of(6), "getblock.io");

    try {
      BitcoinFeeResponse response = restTemplate.postForObject(
          bitcoinRpcUrl,
          new HttpEntity<>(payload, headers),
          BitcoinFeeResponse.class);

      BitcoinFeeResult result = Optional.ofNullable(response)
          .map(BitcoinFeeResponse::result)
          .orElseThrow(() -> new IllegalStateException("Missing result in Bitcoin fee response"));

      if (result.feeRate() == null) {
        throw new IllegalStateException("Missing fee rate in Bitcoin response");
      }

      double feeRate = round(result.feeRate().doubleValue());
      int targetBlocks = Optional.ofNullable(result.blocks()).orElse(6);

      return new BitcoinFee(feeRate, targetBlocks);
    } catch (RestClientException ex) {
      throw new IllegalStateException("Failed to fetch Bitcoin fee info", ex);
    }
  }

  private double weiHexToGwei(String hex) {
    if (hex == null || hex.isEmpty())
      return 0d;

    String normalized = hex.startsWith("0x") ? hex.substring(2) : hex;
    if (normalized.isEmpty())
      return 0d;

    BigInteger wei = new BigInteger(normalized, 16);
    BigDecimal gwei = new BigDecimal(wei).divide(BigDecimal.valueOf(1_000_000_000L), 9, RoundingMode.HALF_UP);
    return gwei.doubleValue();
  }

  private double round(double value) {
    return BigDecimal.valueOf(value).setScale(6, RoundingMode.HALF_UP).doubleValue();
  }
}
