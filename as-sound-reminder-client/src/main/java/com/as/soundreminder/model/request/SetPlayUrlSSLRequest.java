package com.as.soundreminder.model.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SetPlayUrlSSLRequest {

    private String caCert;
    private String clientCert;
    private String privateKey;
}
