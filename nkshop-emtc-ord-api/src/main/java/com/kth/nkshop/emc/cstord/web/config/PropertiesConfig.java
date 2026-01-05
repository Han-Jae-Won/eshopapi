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

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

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
@EnableConfigurationProperties
public class PropertiesConfig {
    /*
    @Component
    @ConfigurationProperties(prefix = "img.ec.root")
    public class ImgECRootPath {
        private List<String> path;

        public List<String> getPath() {
            return path;
        }

        public void setPath(List<String> path) {
            this.path = path;
        }
    }
    
    @Component
    @ConfigurationProperties(prefix = "img.mc.root")
    public class ImgMCRootPath {
        private List<String> path;

        public List<String> getPath() {
            return path;
        }

        public void setPath(List<String> path) {
            this.path = path;
        }
    }
    
    @Component
    @ConfigurationProperties(prefix = "img.common.root")
    public class ImgCommonRootPath {
        private List<String> path;

        public List<String> getPath() {
            return path;
        }

        public void setPath(List<String> path) {
            this.path = path;
        }
    }
    
    @Component
    @ConfigurationProperties(prefix = "js.ec.root")
    public class JsECRootPath {
        private List<String> path;

        public List<String> getPath() {
            return path;
        }

        public void setPath(List<String> path) {
            this.path = path;
        }
    }
    
    @Component
    @ConfigurationProperties(prefix = "js.mc.root")
    public class JsMCRootPath {
        private List<String> path;

        public List<String> getPath() {
            return path;
        }

        public void setPath(List<String> path) {
            this.path = path;
        }
    }
    
    @Component
    @ConfigurationProperties(prefix = "js.common.root")
    public class JsCommonRootPath {
        private List<String> path;

        public List<String> getPath() {
            return path;
        }

        public void setPath(List<String> path) {
            this.path = path;
        }
    }
    
    @Component
    @ConfigurationProperties(prefix = "css.ec.root")
    public class CssECRootPath {
        private List<String> path;

        public List<String> getPath() {
            return path;
        }

        public void setPath(List<String> path) {
            this.path = path;
        }
    }
    
    @Component
    @ConfigurationProperties(prefix = "css.mc.root")
    public class CssMCRootPath {
        private List<String> path;

        public List<String> getPath() {
            return path;
        }

        public void setPath(List<String> path) {
            this.path = path;
        }
    }
    
    @Component
    @ConfigurationProperties(prefix = "css.common.root")
    public class CssCommonRootPath {
        private List<String> path;

        public List<String> getPath() {
            return path;
        }

        public void setPath(List<String> path) {
            this.path = path;
        }
    }
    */
    @Component
    @ConfigurationProperties(prefix = "static.root")
    public class StaticRootPath {
        private List<String> path;

        public List<String> getPath() {
            return path;
        }

        public void setPath(List<String> path) {
            this.path = path;
        }
    }
    
    @Component
    @ConfigurationProperties(prefix = "img.root")
    public class ImgRootPath {
        
        private List<String> path;

        public List<String> getPath() {
            return path;
        }

        public void setPath(List<String> path) {
            this.path = path;
        }
    }
}

