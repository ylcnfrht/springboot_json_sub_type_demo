package com.ylcnfrht.blockchainfeeservice.rpc.bitcoin;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;

public record BitcoinFeeResponse(
		@JsonProperty("result") BitcoinFeeResult result) {

	public record BitcoinFeeResult(
			@JsonProperty("feerate") BigDecimal feeRate,
			@JsonProperty("blocks") Integer blocks) {
	}
}

