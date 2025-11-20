package com.ylcnfrht.blockchainfeeservice.rpc.bitcoin;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public record BitcoinFeeRequest(
		@JsonProperty("jsonrpc") String jsonrpc,
		@JsonProperty("method") String method,
		@JsonProperty("params") List<Object> params,
		@JsonProperty("id") String id) {
}

