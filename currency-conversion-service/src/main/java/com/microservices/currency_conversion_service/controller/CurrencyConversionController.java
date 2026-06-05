package com.microservices.currency_conversion_service.controller;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.microservices.currency_conversion_service.CurrencyExchangeProxy;
import com.microservices.currency_conversion_service.bean.CurrencyConversion;

@RestController
public class CurrencyConversionController {
	
	@Autowired
	private CurrencyExchangeProxy proxy;

	@GetMapping("/currency-conversion/from/{from}/to/{to}/quantity/{quantity}")
	public CurrencyConversion calculateCurrencyConversion(@PathVariable String from, @PathVariable String to,
			@PathVariable BigDecimal quantity) {

		Map<String,String> uriVariable = new HashMap<>();
		uriVariable.put("from",from);
		uriVariable.put("to",to);
		ResponseEntity<CurrencyConversion> responceEntity = new RestTemplate().getForEntity("http://localhost:8000/currency-exchange/from/{from}/to/{to}",
				CurrencyConversion.class,uriVariable);
		
		CurrencyConversion currencyConversion = responceEntity.getBody();
		
		currencyConversion.setQuantity(quantity);
		currencyConversion.setTotalCalculatedAmount(currencyConversion.getConversionMultiple().multiply(quantity));

		return currencyConversion;
	}
	
	@GetMapping("/currency-conversion-feign/from/{from}/to/{to}/quantity/{quantity}")
	public CurrencyConversion calculateCurrencyConversionFeign(@PathVariable String from, @PathVariable String to,
			@PathVariable BigDecimal quantity) {

		CurrencyConversion currencyConversion = proxy.retriveExchangeValue(from, to);
		
		currencyConversion.setQuantity(quantity);
		currencyConversion.setTotalCalculatedAmount(currencyConversion.getConversionMultiple().multiply(quantity));

		return currencyConversion;
	}

}
