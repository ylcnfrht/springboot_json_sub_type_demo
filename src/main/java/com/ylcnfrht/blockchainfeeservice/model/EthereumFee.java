package com.ylcnfrht.blockchainfeeservice.model;

public class EthereumFee extends BlockchainFee {

  private double gasPrice;
  private double baseFee;

  public EthereumFee() {
    super("ETH");
  }

  public EthereumFee(double gasPrice, double baseFee) {
    super("ETH");
    this.gasPrice = gasPrice;
    this.baseFee = baseFee;
  }

  public double getGasPrice() {
    return gasPrice;
  }

  public void setGasPrice(double gasPrice) {
    this.gasPrice = gasPrice;
  }

  public double getBaseFee() {
    return baseFee;
  }

  public void setBaseFee(double baseFee) {
    this.baseFee = baseFee;
  }
}
