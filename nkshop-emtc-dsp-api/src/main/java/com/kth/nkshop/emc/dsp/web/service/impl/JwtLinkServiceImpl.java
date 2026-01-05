package com.kth.nkshop.emc.dsp.web.service.impl;

import com.kth.nkshop.emc.dsp.web.model.JwtLinkData;
import com.kth.nkshop.emc.dsp.web.model.JwtLinkTokenVerifyResultEnum;
import com.kth.nkshop.emc.dsp.web.service.JwtLinkService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.crypto.spec.SecretKeySpec;
import java.security.Key;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service("DspJwtLinkServiceImpl")
@Slf4j
public class JwtLinkServiceImpl implements JwtLinkService {
    final static String internalKey = "30598ac5d0767973331652c5b1bb2e200ebe278e5dc61c6f9ea3dab5d0d1fc3b8e76fa67a706fae98d57426fde381176400e3eaa2d0c583835be3991e28d467b";
    final static Key internalSecretKey;
    final static Map<String, String> issuerToAllCoId = new HashMap<>();
    final static int JWT_TOKEN_VALID_SECONDS = 10; // 10 초

    static byte[] hexStringToByteArray(String s) {
        int len = s.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4)
                    + Character.digit(s.charAt(i + 1), 16));
        }
        return data;
    }

    static {
        // 혹시나 나중에 서비스 대상 늘어나면 DB 로~
        issuerToAllCoId.put("giftishowbiz", "100267");

        internalSecretKey = new SecretKeySpec(hexStringToByteArray(internalKey), "HS512");
    }

    public JwtLinkData parse(String token){
        final Date now = new Date();
        JwtLinkData data = new JwtLinkData();
        try{
            if( !StringUtils.isEmpty(token) ){
                final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

                final Claims claims = Jwts.parser().setSigningKey(internalSecretKey).parseClaimsJws(token).getBody();
                final String issuer = claims.getIssuer(); // giftishowbiz
                final String type = claims.get("type", String.class);
                final Date created = claims.getIssuedAt();

                if(StringUtils.isEmpty(issuer))
                    throw new IllegalArgumentException("발행자 정보가 없습니다");
                if(!issuerToAllCoId.containsKey(issuer))
                    throw new IllegalArgumentException("발행자 정보가 잘못되었습니다");
                if(StringUtils.isEmpty(type))
                    throw new IllegalArgumentException("유형 정보가 없습니다");
                if(now.before(created)) {
                    log.info("parsed :: now = " + sdf.format(now) + ", created = " + sdf.format(created));
                    throw new IllegalArgumentException("토큰 생성 시각이 잘못 됐습니다");
                }

                log.info("parsed :: now = " + sdf.format(now) + ", created = " + sdf.format(created));
                data.setIssuer(issuer);
                data.setAllCoId( issuerToAllCoId.get(issuer));
                data.setResult( now.getTime() > (created.getTime() + JWT_TOKEN_VALID_SECONDS * 1000) ? JwtLinkTokenVerifyResultEnum.EXPIRED : JwtLinkTokenVerifyResultEnum.OK);
            }else{
                data.setResult( JwtLinkTokenVerifyResultEnum.NONE );
            }
        }
        catch (Exception e){
            log.error("토큰 확인 중 오류. token = [" + token + "], 현재시각 = " + (new Date().getTime() / 1000), e);
            data.setResult(JwtLinkTokenVerifyResultEnum.INVALID);
        }
        return data;
    }
}
