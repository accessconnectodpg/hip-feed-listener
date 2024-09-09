package com.hip.feedlistener.rabbit;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class DataFlowDelete {
    private String consentId;
    private String consentRequestId;
    private String hiuId;
}
