package com.ylcnfrht.blockchainfeeservice.model;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXISTING_PROPERTY, property = "blockchain", visible = true)
@JsonSubTypes({
    @JsonSubTypes.Type(value = EthereumFee.class, name = "ETH"),
    @JsonSubTypes.Type(value = BitcoinFee.class, name = "BTC")
})
public abstract class BlockchainFee {

  private String blockchain;

  protected BlockchainFee() {
  }

  protected BlockchainFee(String blockchain) {
    this.blockchain = blockchain;
  }

  public String getBlockchain() {
    return blockchain;
  }

  public void setBlockchain(String blockchain) {
    this.blockchain = blockchain;
  }
}
