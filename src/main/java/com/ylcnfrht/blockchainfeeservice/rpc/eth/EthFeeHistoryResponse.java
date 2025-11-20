package com.ylcnfrht.blockchainfeeservice.rpc.eth;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public record EthFeeHistoryResponse(
		@JsonProperty("result") EthFeeHistoryResult result) {

	public record EthFeeHistoryResult(
			@JsonProperty("baseFeePerGas") List<String> baseFeePerGas,
			@JsonProperty("reward") List<List<String>> reward) {
	}
}

