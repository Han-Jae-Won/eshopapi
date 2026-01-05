package com.kth.nkshop.emc.cstord.web.util;

import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.crypto.ECDSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.security.KeyFactory;
import java.security.interfaces.ECPrivateKey;
import java.util.Base64;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Date;

/**
 * SNS 유틸 함수
 *
 * @author jungmo
 * @version 1.0
 * @see <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일         수정자       수정내용
 * ----------     --------     -------------------
 * 25. 8. 26.        jungmo      최초 생성
 * </pre>
 * @since 25. 8. 26.
 */
@Component
public class SNSUtil {

    @Value("${apple.team.id:}")
    private String appleTeamId;

    @Value("${apple.key.id:}")
    private String appleKeyId;

    @Value("${apple.primarykey:}")
    private String applePrimaryKey;

    /**
     * 애플 로그인 토큰을 얻기위한   생성
     * @return
     * @throws Exception
     */
    public String generateClientSecret(String clientId) throws Exception {
        ECPrivateKey privateKey = getPrivateKey();

        JWSHeader header = new JWSHeader.Builder(JWSAlgorithm.ES256)
                .keyID(appleKeyId)
                .type(JOSEObjectType.JWT)
                .build();

        long now = System.currentTimeMillis() / 1000L;
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(appleTeamId)
                .issueTime(new Date(now * 1000))
                .expirationTime(new Date((now + 15777000) * 1000))
                .audience("https://appleid.apple.com")
                .subject(clientId)
                .build();

        SignedJWT signedJWT = new SignedJWT(header, claims);
        JWSSigner signer = new ECDSASigner(privateKey);
        signedJWT.sign(signer);

        return signedJWT.serialize();
    }

    /**
     * Primary key 생성
     * @return
     * @throws Exception
     */
    public ECPrivateKey getPrivateKey() throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(applePrimaryKey);
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("EC"); // Apple p8은 EC 키
        return (ECPrivateKey) keyFactory.generatePrivate(keySpec);
    }
}
