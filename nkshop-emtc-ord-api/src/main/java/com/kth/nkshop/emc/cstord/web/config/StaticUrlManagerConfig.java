/**
 * [KShopping] version [1.0.0]
 *
 *  Copyright ⓒ [2018] kth corp. All rights reserved.
 *
 *  This is a proprietary software of kth corp, and you may not use this file except in
 *  compliance with license agreement with kth corp. Any redistribution or use of this
 *  software, with or without modification shall be strictly prohibited without prior written
 *  approval of kth corp, and the copyright notice above does not evidence any actual or
 *  intended publication of such software.
 *
 */

package com.kth.nkshop.emc.cstord.web.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.kth.nkshop.emc.common.web.StaticUrlManager;

/**
 * [class 설명] 
 *
 * @author stkim7
 * @since 2018. 11. 16.
 * @version 1.0.0
 * @see
 *
 * <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018. 11. 16.    stkim7        최초작성
 * </pre>
 */

@Configuration
public class StaticUrlManagerConfig {
    /*
    @Autowired
    PropertiesConfig.ImgECRootPath imgECRootPath;
    
    @Autowired
    PropertiesConfig.ImgMCRootPath imgMCRootPath;
    
    @Autowired
    PropertiesConfig.ImgCommonRootPath imgCommonRootPath;

    @Autowired
    PropertiesConfig.JsECRootPath jsECRootPath;

    @Autowired
    PropertiesConfig.JsMCRootPath jsMCRootPath;
    
    @Autowired
    PropertiesConfig.JsCommonRootPath jsCommonRootPath;
    
    @Autowired
    PropertiesConfig.CssECRootPath cssECRootPath;

    @Autowired
    PropertiesConfig.CssMCRootPath cssMCRootPath;
    
    @Autowired
    PropertiesConfig.CssCommonRootPath cssCommonRootPath;
    */
    @Autowired
    PropertiesConfig.StaticRootPath staticRootPath;
    
    @Autowired
    PropertiesConfig.ImgRootPath imgRootPath;
    
    @Bean
    public StaticUrlManager staticUrlManager() {
        StaticUrlManager staticUrlManager = new StaticUrlManager();
        /*
        if (imgECRootPath != null) {
            staticUrlManager.setImgECRootPath(imgECRootPath.getPath().size(), 
                    imgECRootPath.getPath().stream().toArray(String[]::new));
        } else {
            staticUrlManager.setImgECRootPath(0, null);
        }
        
        if (imgMCRootPath != null) {
            staticUrlManager.setImgMCRootPath(imgMCRootPath.getPath().size(), 
                    imgMCRootPath.getPath().stream().toArray(String[]::new));
        } else {
            staticUrlManager.setImgMCRootPath(0, null);
        }
        
        if (imgCommonRootPath != null) {
            staticUrlManager.setImgCommonRootPath(imgCommonRootPath.getPath().size(), 
                    imgCommonRootPath.getPath().stream().toArray(String[]::new));
        } else {
            staticUrlManager.setImgCommonRootPath(0, null);
        }

        if (jsECRootPath != null) {
            staticUrlManager.setJsECRootPath(jsECRootPath.getPath().size(), 
                    jsECRootPath.getPath().stream().toArray(String[]::new));
        } else {
            staticUrlManager.setJsECRootPath(0, null);
        }
        
        if (jsMCRootPath != null) {
            staticUrlManager.setJsMCRootPath(jsMCRootPath.getPath().size(), 
                    jsMCRootPath.getPath().stream().toArray(String[]::new));
        } else {
            staticUrlManager.setJsMCRootPath(0, null);
        }
        
        if (jsCommonRootPath != null) {
            staticUrlManager.setJsCommonRootPath(jsCommonRootPath.getPath().size(), 
                    jsCommonRootPath.getPath().stream().toArray(String[]::new));
        } else {
            staticUrlManager.setJsCommonRootPath(0, null);
        }

        if (cssECRootPath != null) {
            staticUrlManager.setCssECRootPath(cssECRootPath.getPath().size(), 
                    cssECRootPath.getPath().stream().toArray(String[]::new));
        } else {
            staticUrlManager.setCssECRootPath(0, null);
        }
        
        if (cssMCRootPath != null) {
            staticUrlManager.setCssMCRootPath(cssMCRootPath.getPath().size(), 
                    cssMCRootPath.getPath().stream().toArray(String[]::new));
        } else {
            staticUrlManager.setCssMCRootPath(0, null);
        }
        
        if (cssCommonRootPath != null) {
            staticUrlManager.setCssCommonRootPath(cssCommonRootPath.getPath().size(), 
                    cssCommonRootPath.getPath().stream().toArray(String[]::new));
        } else {
            staticUrlManager.setCssCommonRootPath(0, null);
        }
        */
        if (staticRootPath != null) {
            staticUrlManager.setStaticRootDomain(staticRootPath.getPath().size(), 
                    staticRootPath.getPath().stream().toArray(String[]::new));
        } else {
            staticUrlManager.setStaticRootDomain(0, null);
        }
        
        if (imgRootPath != null) {
            staticUrlManager.setImgRootDomain(imgRootPath.getPath().size(), 
                    imgRootPath.getPath().stream().toArray(String[]::new));
        } else {
            staticUrlManager.setImgRootDomain(0, null);
        }

        return staticUrlManager;
    }
}
