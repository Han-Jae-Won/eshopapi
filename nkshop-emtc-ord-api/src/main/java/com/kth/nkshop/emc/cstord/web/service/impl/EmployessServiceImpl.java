/**
 * [KShopping] version [1.0.0]
 * <p>
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 * <p>
 * This is a proprietary software of kth corp, and you may not use this file except in
 * compliance with license agreement with kth corp. Any redistribution or use of this
 * software, with or without modification shall be strictly prohibited without prior written
 * approval of kth corp, and the copyright notice above does not evidence any actual or
 * intended publication of such software.
 */
package com.kth.nkshop.emc.cstord.web.service.impl;

import static com.kth.nkshop.emc.cstord.web.util.ServletUtil.getOriginHeader;

import java.util.List;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.tvapp.util.CommonsUtil;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.cstord.web.service.EmployessService;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.EmployeeMapper;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.employee.EmployeeFindRVO;
import com.kth.nkshop.emtc.domain.cst.employee.EmployeeFindSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;

/**
 * [class 설명]
 *
 * @author yhmoon76
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.02.08    yhmoon76        최초작성
 * 2019.03.19    이세훈          목록조회, 삭제
 *      </pre>
 * @since 2019.02.08
 */
@Service("CstEmployessServiceImpl")
public class EmployessServiceImpl implements EmployessService {
    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;

    /* Api 호출 URL */
    @Value("${web.custord.url}")
    private String custUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    StaticUrlManager staticUrlManager;

    @Autowired (required=true)
    private HttpServletRequest request;

    @Autowired
    private EmployeeMapper  employeeMapper;

   /**
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
     * @throws ViewException
    * @see com.kth.nkshop.emc.cstord.web.service.EmployessService#sendMail(com.kth.nkshop.emtc.domain.cst.employee.EmployeeMailSVO)
    */
   @Override
   public EmployeeFindRVO checkDupEmployeeMail(String email) throws RestException{
       // TODO Auto-generated method stub
       boolean status = false;

       EmployeeFindRVO rvo = new EmployeeFindRVO();

       try {
           RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendGETRestFul(ordApiUrl + "/employee/checkDupEmployee/" + email, RestResponse.class, restUtil.getHeader())).getBody();
           if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
            rvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<EmployeeFindRVO>() {});
           }
       } catch (ResourceAccessException e) {
           if (e.getCause() instanceof RestException) {
               throw (RestException) e.getCause();
           } else {
               throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
           }
       } catch (Exception e) {
           throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
       }
       return rvo;
   }

   /**
    * [메소드 설명] 임직원 인증
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @throws ViewException
    * @see com.kth.nkshop.emc.cstord.web.service.EmployessService#sendMail(com.kth.nkshop.emtc.domain.cst.employee.EmployeeMailSVO)
    */

   @Override
   public boolean updateEmYn(EmployeeFindSVO employeeFindSVO) throws RestException{
       // TODO Auto-generated method stub
       boolean status = false;

       CommonUtil.setSystemId(employeeFindSVO);

       try {
           RestResponse<?> restResponse = ((ResponseEntity<RestResponse<?>>) restUtil.sendPOSTRestFul(ordApiUrl + "/employee/employeeAuth", employeeFindSVO, RestResponse.class, getOriginHeader())).getBody(); // 250915 emtc.cstord.api SessionUtil 사용으로 헤더 적용
           if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
               status = true;
           }
       } catch (ResourceAccessException e) {
           if (e.getCause() instanceof RestException) {
               throw (RestException) e.getCause();
           } else {
               throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
           }
       } catch (Exception e) {
           throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
       }
       return status;
   }

   // 임직원 중복 방지 처리
   @Override
   public boolean withdrawal(EmployeeFindSVO employeeFindSVO) throws RestException{
       // TODO Auto-generated method stub
       boolean status = false;

       CommonUtil.setSystemId(employeeFindSVO);
       
       try {
           RestResponse<?> restResponse = ((ResponseEntity<RestResponse<?>>) restUtil.sendPOSTRestFul(ordApiUrl + "/employee/withdrawal", employeeFindSVO, RestResponse.class, getOriginHeader())).getBody(); // 250915 emtc.cstord.api SessionUtil 사용으로 헤더 적용
           if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
               status = true;
           }
       } catch (ResourceAccessException e) {
           if (e.getCause() instanceof RestException) {
               throw (RestException) e.getCause();
           } else {
               throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
           }
       } catch (Exception e) {
           throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
       }
       return status;
   }
   
   @Override
   public List<CommCodeVO> baseExempDmList() throws RestException{

     return employeeMapper.getBaseExempDmList();
   }
     
}
