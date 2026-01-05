package com.kth.nkshop.emtc.dsp.api.model;

import lombok.Data;

@Data
public class AppSplashImageDetail {
    String splshImgDtlTpCd;
    String splshImgDtlTpNm;

    String ctntPtNm;
    String ctntFlNm;
    String ctntflId;

    String imgUrl; // CTNT_PT_NM + CTNT_FL_NM

    String usrDfnt1Val; // 이미지 해상도 표시 텍스트
    String usrDfnt2Val; // Y 축 비율
    String usrDfnt3Val; // X 축 비율
    String usrDfnt4Val; // 기본 이미지 여부

    String tmnlNm;  /* 단말 유형 명칭 android (001), iOS (002)  */

    String splshPctrUrlAddr;
}
