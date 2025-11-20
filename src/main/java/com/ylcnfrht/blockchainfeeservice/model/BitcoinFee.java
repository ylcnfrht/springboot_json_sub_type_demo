package com.ylcnfrht.blockchainfeeservice.model;

public class BitcoinFee extends BlockchainFee {

  private double feeRate;
  private int targetBlocks;

  public BitcoinFee() {
    super("BTC");
  }

  public BitcoinFee(double feeRate, int targetBlocks) {
    super("BTC");
    this.feeRate = feeRate;
    this.targetBlocks = targetBlocks;
  }

  public double getFeeRate() {
    return feeRate;
  }

  public void setFeeRate(double feeRate) {
    this.feeRate = feeRate;
  }

  public int getTargetBlocks() {
    return targetBlocks;
  }

  public void setTargetBlocks(int targetBlocks) {
    this.targetBlocks = targetBlocks;
  }
}
