package com.kth.nkshop.emc.cstord.web.util;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import nl.captcha.Captcha;
import nl.captcha.audio.AudioCaptcha;
import nl.captcha.backgrounds.GradiatedBackgroundProducer;
import nl.captcha.servlet.CaptchaServletUtil;
import nl.captcha.text.producer.NumbersAnswerProducer;
import nl.captcha.text.producer.TextProducer;

import java.util.Map;

public class CaptchaUtil {

	private static Logger logger = LoggerFactory.getLogger(CaptchaUtil.class);

    public CaptchaUtil() {
        
    }
    
	public void captchaImg(HttpServletRequest request, HttpServletResponse response, Map<String, String> params){
        Captcha captcha = new Captcha.Builder(200,  60)
        .addText(new NumbersAnswerProducer(6))
        .addNoise().addNoise().addNoise()
        .addBackground(new GradiatedBackgroundProducer())
        .build();
        
        response.setHeader("Cache-Control", "no-cache");
        response.setDateHeader("Expires", 0);
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Max-Age", 0);
        response.setContentType("image/png");

		// 리엑트 컴포넌트의 중복 요청으로 인한 방어코드
		if (params != null) {
			// 이전 랜덤값과 다른 값이 들어왔을 경우만 세션 업데이트
			if(!params.keySet().iterator().next().equals(request.getSession().getAttribute("captchaRandom"))) {
				CaptchaServletUtil.writeImage(response,  captcha.getImage());

				request.getSession().setAttribute("captcha", captcha.getAnswer());
				request.getSession().setAttribute("captchaRandom", params.keySet().iterator().next());
			}
		} else {
			CaptchaServletUtil.writeImage(response,  captcha.getImage());

			request.getSession().setAttribute("captcha", captcha.getAnswer());
		}
    }
	
	public void captchaSound(HttpServletRequest request, HttpServletResponse response){
		
		HttpSession session = request.getSession(); 
		String getAnswer = (String) session.getAttribute("captcha");
		
		TextProducer tp = new TextProducer() {
			@Override
			public String getText() {
				return getAnswer;
			}
		};
		
		AudioCaptcha audiocaptcha = new AudioCaptcha.Builder().addAnswer(tp)/* .addNoise() */ /*잡음 추가*/ .build();
		CaptchaServletUtil.writeAudio(response, audiocaptcha.getChallenge());
		
	}

}
