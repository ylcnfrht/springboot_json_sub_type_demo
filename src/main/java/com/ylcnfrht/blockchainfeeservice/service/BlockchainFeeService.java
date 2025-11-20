package com.ylcnfrht.blockchainfeeservice.service;

import com.ylcnfrht.blockchainfeeservice.model.BlockchainFee;

public interface BlockchainFeeService {

  BlockchainFee getFee(String blockchain);

}
