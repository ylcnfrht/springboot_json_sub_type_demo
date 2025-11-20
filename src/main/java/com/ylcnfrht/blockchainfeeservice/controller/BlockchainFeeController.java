package com.ylcnfrht.blockchainfeeservice.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ylcnfrht.blockchainfeeservice.model.BlockchainFee;
import com.ylcnfrht.blockchainfeeservice.service.BlockchainFeeService;

@RestController
@RequestMapping
public class BlockchainFeeController {

  private final BlockchainFeeService blockchainFeeService;

  public BlockchainFeeController(BlockchainFeeService blockchainFeeService) {
    this.blockchainFeeService = blockchainFeeService;
  }

  @GetMapping("/getFee")
  public ResponseEntity<BlockchainFee> getFee(@RequestParam String blockchain) {
    return ResponseEntity.ok(blockchainFeeService.getFee(blockchain));
  }
}
