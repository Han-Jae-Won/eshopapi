package com.kth.nkshop.emc.cstord.web.controller.emc;

import java.util.Enumeration;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.web.CustomModelAndView;
import com.kth.nkshop.emc.common.web.StaticUrlManager;

@Controller
public class ASISRedirectEMCController {

	private static final Logger LOG = LoggerFactory.getLogger(ASISRedirectEMCController.class);
	
	@Autowired
    private StaticUrlManager staticUrlManager;
	/*
	* 미사용 삭제
	@RequestMapping("/customer/mypage/main")
    public ModelAndView tvshop(HttpServletRequest request) throws ViewException {
        CustomModelAndView mv = new CustomModelAndView(staticUrlManager);
        mv.setView(new RedirectView("/custord/mypage/auth/main", true, false));
        return mv;
    }
    * */
}
