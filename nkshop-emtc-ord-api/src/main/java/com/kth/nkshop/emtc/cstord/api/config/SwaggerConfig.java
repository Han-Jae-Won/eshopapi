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

package com.kth.nkshop.emtc.cstord.api.config;

import java.util.ArrayList;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RequestMethod;
import com.google.common.base.Predicates;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.builders.ResponseMessageBuilder;
import springfox.documentation.schema.ModelRef;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.ResponseMessage;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

 /**
 * Swagger ui 설정 클래스
 *
 * @author stkim7
 * @since 2018. 12. 5.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018. 12. 5.    stkim7        최초작성
 *      </pre>
 */

@Configuration
@EnableSwagger2
public class SwaggerConfig {
    /**
     * Docket를 생성하는 메소드
     * @return Docket
     */
    @Bean
    public Docket api() {
        return new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(apiInfo("ORDER WEB REST API","ORDER WEB REST API LIST"))
                .groupName("ORDER WEB REST API")
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.kth.nkshop.emc.cstord.web.controller.api"))
                .paths(PathSelectors.any())
                .build()
                .useDefaultResponseMessages(false)
                .globalResponseMessage(RequestMethod.GET,
                        makeResponseMessage(new ResponseMessageBuilder()
                                        .code(500)
                                        .message("Internal Server Error")
                                        .responseModel(new ModelRef("Error"))
                                        .build(),
                                new ResponseMessageBuilder()
                                        .code(400)
                                        .message("Bad Request")
                                        .build(),
                                new ResponseMessageBuilder()
                                        .code(404)
                                        .message("Not Found")
                                        .build()));
    }
    
    @Bean
    public Docket webApi() {
        return new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(apiInfo("ORDER WEB API","ORDER WEB API LIST"))
                .groupName("ORDER WEB API")
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.kth.nkshop.emtc.cstord.api.controller"))
                .paths(PathSelectors.any())
                .build()
                .useDefaultResponseMessages(false)
                .globalResponseMessage(RequestMethod.GET,
                        makeResponseMessage(new ResponseMessageBuilder()
                                        .code(500)
                                        .message("Internal Server Error")
                                        .responseModel(new ModelRef("Error"))
                                        .build(),
                                new ResponseMessageBuilder()
                                        .code(400)
                                        .message("Bad Request")
                                        .build(),
                                new ResponseMessageBuilder()
                                        .code(404)
                                        .message("Not Found")
                                        .build()));
    }
    
    @Bean
    public Docket orderApi() {
        return new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(apiInfo("ORDER EMC API","ORDER EMC API LIST"))
                .groupName("ORDER EMC API")
                .select()
                .apis(Predicates.or(RequestHandlerSelectors.basePackage("com.kth.nkshop.emc.cstord.web.controller.emc")
                                  ,RequestHandlerSelectors.basePackage("com.kth.nkshop.emc.cstord.web.controller.ec")
                                  ,RequestHandlerSelectors.basePackage("com.kth.nkshop.emc.cstord.web.controller.mc")
                    ))
                .paths(PathSelectors.any())
                .build()
                .useDefaultResponseMessages(false)
                .globalResponseMessage(RequestMethod.GET,
                        makeResponseMessage(new ResponseMessageBuilder()
                                        .code(500)
                                        .message("Internal Server Error")
                                        .responseModel(new ModelRef("Error"))
                                        .build(),
                                new ResponseMessageBuilder()
                                        .code(400)
                                        .message("Bad Request")
                                        .build(),
                                new ResponseMessageBuilder()
                                        .code(404)
                                        .message("Not Found")
                                        .build()));
    }
    
    /**
     * ApiInfo를 생성하는 메소드
     * @return ApiInfo
     */
    private ApiInfo apiInfo(String title, String description) {
      return new ApiInfoBuilder()
              .title(title)
              .description(description)
              .version("1.0.0")
              .build();
    }
    
    /**
     * Response message를 만드는 메소드
     * @param reponseMessages
     * @return ResponseMessage List
     */
    private List<ResponseMessage> makeResponseMessage(ResponseMessage...reponseMessages) {
        List<ResponseMessage> list = new ArrayList<ResponseMessage>();
        
        for(ResponseMessage responseMessage : reponseMessages) {
            list.add(responseMessage);
        }
        
        return list;
    }
}
