package com.payflow.fraud.service;

/**
 * The external scorer's shape: account refs as strings, amounts in minor units, a raw risk score.
 * Nothing outside this package should ever see this interface.
 */
public interface ThirdPartyFraudApi {

    int riskScore(String accountRef, long amountInMinorUnits);
}
