/**
 * [KShopping] version [1.0.0]
 * <p>
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 * <p>
 * This is a proprietary software of kth corp, and you may not use this file except in compliance
 * with license agreement with kth corp. Any redistribution or use of this software, with or without
 * modification shall be strictly prohibited without prior written approval of kth corp, and the
 * copyright notice above does not evidence any actual or intended publication of such software.
 */
package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.cstord.api.dao.dspdb.AddressDspDbMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.AddressMapper;
import com.kth.nkshop.emtc.cstord.api.service.AddressService;
import com.kth.nkshop.emtc.cstord.api.service.CodeService;
import com.kth.nkshop.emtc.cstord.api.service.CustomerService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.address.*;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindCstIdSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerTelNoSVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductManualDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductWithRelevantInfoRVO;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Pattern;

import static com.kth.nkshop.emc.common.util.CodeConstants.*;

/**
 * [class 설명]
 *
 * @author yhmoon76
 * @version 1.0.0
 * @see
 * 
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018.12.17    yhmoon76        최초작성
 *      </pre>
 * 
 * @since 2018.12.17
 */
@Service
public class AddressServiceImpl implements AddressService {
    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(AddressService.class);

    @Autowired
    private AddressMapper addressMapper;
    
    @Autowired
    private AddressDspDbMapper dspMapper;

    @Value("${emtc.gateway.url}")
    private String emtcGWUrl;

    @Autowired
    private RestUtil restUtil;
    
    @Autowired
    private CustomerService custService;
    
    @Autowired
    private CodeService codeService;

    @Value("${api.dsp.url}")
    private String dspApiUrl;
    

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public CustomerDeliveryAddressDetailRVO findDeliveryAddressDetail(
            CustomerDeliveryAddressDetailSVO customerDeliveryAddressDetailSVO) {
        return addressMapper.selectDeliveryAddressDetail(customerDeliveryAddressDetailSVO);
    }
    
    @Override
    public CustomerDeliveryAddressDetailRVO findDeliveryAddressDetail(
            CustomerDeliveryAddressDetailModifySVO customerDeliveryAddressDetailModifySVO) {
        
        CustomerDeliveryAddressDetailSVO        csutAddrDetailSVO         = new CustomerDeliveryAddressDetailSVO();
        
        csutAddrDetailSVO.setCstDlvAddrId(customerDeliveryAddressDetailModifySVO.getCstDlvAddrId());
        
        return addressMapper.selectDeliveryAddressDetail(csutAddrDetailSVO);
    }

    @Override
    public CustomerDeliveryAddressDetailRVO findPaymentAddressDetail(DlvMsgHsrSVO dlvMsgHsrSVO) {
        CustomerDeliveryAddressDetailRVO addressRVO = new CustomerDeliveryAddressDetailRVO();

        addressRVO = addressMapper.selectPaymentAddressDetail(dlvMsgHsrSVO);

        if(null != addressRVO) {
            boolean addrUseYn = false;
            try {
                addrUseYn = chkAddrUseYn(addressRVO);
            } catch(IllegalAccessException e) {
                LOG.warn(e.getMessage(), e);
            }

            if(!addrUseYn) {
                addressRVO = null;
            }
        }

        return addressRVO;
        //return addressMapper.selectPaymentAddressDetail(dlvMsgHsrSVO);
    }
    
    @Override
    public CustomerDeliveryAddressDetailRVO findBasicDeliveryAddressDetail(CustomerDeliveryAddressSVO customerDeliveryAddressSVO) {
        CustomerDeliveryAddressDetailRVO addressRVO = new CustomerDeliveryAddressDetailRVO();

        addressRVO = addressMapper.selectBasicDeliveryAddressDetail(customerDeliveryAddressSVO);

        // 배송지 정보에 특수문자 있을 경우 배송지 없는 상태로 변경 처리 2021-06-28 by Andrew Kim
        if(null != addressRVO) {
            boolean addrUseYn = false;
            try {
                addrUseYn = chkAddrUseYn(addressRVO);    // 배송정보에 특수문자 포함여부 확인
            } catch(IllegalAccessException e) {
                LOG.warn(e.getMessage(), e);
            }

            if(!addrUseYn) {
                addressRVO = null;
            }
        }

        return addressRVO;
        // return addressMapper.selectBasicDeliveryAddressDetail(customerDeliveryAddressSVO);
    }

    @Override
    public PagingVO<CustomerDeliveryAddressDetailRVO> findUserDeliveryAddressList(
            CustomerDeliveryAddressSVO customerDeliveryAddressSVO) throws RestException {
        PagingVO<CustomerDeliveryAddressDetailRVO> pagingVo = new PagingVO<>(customerDeliveryAddressSVO, addressMapper.selectDeliveryAddressCnt(customerDeliveryAddressSVO));
        List<CustomerDeliveryAddressDetailRVO> rvo = addressMapper.selectDeliveryAddresstList(customerDeliveryAddressSVO);

        if (rvo != null && !rvo.isEmpty()) {
            for (CustomerDeliveryAddressDetailRVO detail : rvo) {
                detail.setMaskingCngNm(StringUtil.getMaskingCstNm(detail.getCngNm()));
                detail.setMaskingCngMblTelNo(StringUtil.maskingReceiptCPNum(detail.getCngMblTelofTelNo()+""+detail.getCngMblEchTelNo()));
            }
        }
        pagingVo.setList(rvo);
        return pagingVo;
    }


    @Override
    public PagingVO<CustomerDeliveryAddressDetailRVO> findDeliveryAddresstList(
            CustomerDeliveryAddressSVO customerDeliveryAddressSVO) throws RestException {
        PagingVO<CustomerDeliveryAddressDetailRVO> pagingVo = new PagingVO<>(customerDeliveryAddressSVO, dspMapper.selectDeliveryAddressCnt(customerDeliveryAddressSVO));
        List<CustomerDeliveryAddressDetailRVO> rvo = dspMapper.selectDeliveryAddresstList(customerDeliveryAddressSVO);
        
        pagingVo.setList(rvo);
        return pagingVo;
    }
    
    @Override
    public PagingVO<CustomerDeliveryAddressDetailRVO> findLatelyAddresstList(
            CustomerDeliveryAddressSVO customerDeliveryAddressSVO) throws RestException {
        
        PagingVO<CustomerDeliveryAddressDetailRVO> pagingVo = new PagingVO<>(customerDeliveryAddressSVO, dspMapper.selectDeliveryAddressCnt(customerDeliveryAddressSVO));
        
        // List<CustomerDeliveryAddressDetailRVO> rvo = dspMapper.selectLatelyAddresstList(customerDeliveryAddressSVO);

        List<CustomerDeliveryAddressDetailRVO> rvo = addressMapper.getLatelyAddresstList(customerDeliveryAddressSVO);
        
        for(CustomerDeliveryAddressDetailRVO detail: rvo) {
        	detail.setMaskingCngNm(StringUtil.getMaskingCstNm(detail.getCngNm()));
        	detail.setMaskingCngMblTelNo(StringUtil.maskingReceiptCPNum(detail.getCngMblTelofTelNo()+""+detail.getCngMblEchTelNo()));
        	detail.setMaskingRnmBscAddr(StringUtil.maskingBscAddr(detail.getRnmBscAddr()));
        	detail.setMaskingRnmDtlAddr(StringUtil.maskingStr(detail.getRnmDtlAddr()));
        }
        
/*        
 * 기본배송지가 있을경우 일반배송지가 삭제되는현상 삭제
 * if(rvo != null && rvo.size() > 0){
        	
        	String bscAddrYnTemp = rvo.get(0).getBscAddrYn().trim();
        	
        	for(int i=1; i < rvo.size(); i++) {
        		if("Y".equals(bscAddrYnTemp)) {
        			for(int j=1; j < rvo.size(); j++) {
        				
        				String sortTemp = "";
        				
        				if(rvo.get(j).getSortSeq() != null) {
        					sortTemp = rvo.get(j).getSortSeq().trim();
        				}
        				
        				if("1".equals(sortTemp)) {
        					rvo.remove(j);
        				}
        			}
        		} else {
        			String cstDlvAddrIdTemp = rvo.get(0).getCstDlvAddrId().trim();	
        			
        			for(int j=1; j < rvo.size(); j++) {
        				
        				if(rvo.get(j).getCstDlvAddrId() != null) {
        					if(cstDlvAddrIdTemp.equals(rvo.get(j).getCstDlvAddrId().trim())) {
            					rvo.remove(j);
            				}
        				}
        			}
        		}
        	}   
        }*/
        
        pagingVo.setList(rvo);
        
        return pagingVo;
    }

    /**
    배송지 등록 정책
    1. 기본주소지 수정인 경우
        현재 기본 주소지(99999) 사용여부 N / 기본주소지 N 변경 후
        INSERT 사용여부 Y / 기본주소지 Y
        고객 핸드폰 번호 삭제 후 insert
    */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public boolean addDeliveryAddresstDetail(CustomerDeliveryAddressDetailAddSVO svo) {
    	CustomerDeliveryAddressDetailRVO defaultBasicAddr = new CustomerDeliveryAddressDetailRVO();
    	
    	// 기본배송지로 등록을 체크한경우 기본배송지 조회 (999999,999998도 함께 조회)
        if (CodeConstants.YN_Y.equals(svo.getBscAddrYn())) {
        	CustomerDeliveryAddressSVO basicSVO = new CustomerDeliveryAddressSVO();
            basicSVO.setCstId(svo.getCstId());
            basicSVO.setGabegeYn("Y");
            defaultBasicAddr = findBasicDeliveryAddressDetail(basicSVO);
            
            if (StringUtil.isNotEmpty(svo.getCngMblTelno()) && svo.getCngMblTelno().contains("*")) {
            	// 기본배송지로 등록을 체크한경우 
        		if (defaultBasicAddr == null) {
        			LOG.info("회원 주문 배송지 등록 오류(기본배송지 정보 없음)");
        	        return false;
        		} 
        		
        		svo.setCngMblTelno(defaultBasicAddr.getCngMblTelno());
        		svo.setCngMblIfyTelno(defaultBasicAddr.getCngMblIfyTelno());
        		svo.setCngMblTelofTelNo(defaultBasicAddr.getCngMblTelofTelNo());
        		svo.setCngMblEchTelNo(defaultBasicAddr.getCngMblEchTelNo());
            }
        }
        
        // 마스킹된 정보가 존재할경우 오류 처리 
        boolean	addrMaskingYn = chkAddrMaskingYn(svo);    // 배송정보에 특수문자 포함여부 확인
        
        if(addrMaskingYn) {
        	LOG.info("회원 주문 배송지 등록 오류(마스킹 포함 데이터 존재 )");
        	return false;
        }
        
        // KSHOPSR-16474 모의해킹 관련 방어코드 추가
        svo.setDlvBscAddr(StringUtil.escapeString(svo.getDlvBscAddr()));
        svo.setDlvDtlAddr(StringUtil.escapeString(svo.getDlvDtlAddr()));

    	if ("Y".equals(svo.getUseYn()) && "Y".equals(svo.getBscAddrYn())) {
    		addressMapper.deleteBasicDeliveryAddress(svo);

            /** KSHOPSR-1643 */
            custService.deleteCustomerTelno(svo.getCstId());

            CustomerTelNoSVO        custTelSVO      = new CustomerTelNoSVO();

            custTelSVO.setMdfprId(svo.getMdfprId());
            custTelSVO.setInstprId(svo.getInstprId());
            custTelSVO.setPhoneNo(svo.getCngMblTelno());
            custTelSVO.setCustId(svo.getCstId());

            custService.insertCustomerTelno(custTelSVO);

            /** KSHOPSR-1643 */
        }

        return addressMapper.insertDeliveryAddresstDetail(svo) > 0;
    }

    /**
    배송지 수정 정책
    1. 기본주소지 수정인 경우 
        현재 기본 주소지 사용여부 N / 기본주소지 N 변경 후 
        INSERT 사용여부 Y / 기본주소지 Y
        고객 전화번호 / 핸드폰 번호 삭제 후 insert
    */    
    @Override
    public boolean modifyDeliveryAddresstDetail (
            CustomerDeliveryAddressDetailModifySVO cdadModifySVO) throws RestException {
        
        CustomerDeliveryAddressDetailRVO    defaultAddr     = new CustomerDeliveryAddressDetailRVO();
        boolean                             state           = false;
        // KSHOPSR-16474 모의해킹 관련 방어코드 추가
        cdadModifySVO.setDlvBscAddr(StringUtil.escapeString(cdadModifySVO.getDlvBscAddr()));
        cdadModifySVO.setDlvDtlAddr(StringUtil.escapeString(cdadModifySVO.getDlvDtlAddr()));

        defaultAddr     = findDeliveryAddressDetail(cdadModifySVO);
        
        CustomerDeliveryAddressDetailRVO    defaultBasicAddr     = new CustomerDeliveryAddressDetailRVO();
        
        // 20200629 주문서 개선 
        // 어떤용도인지 모르겠음 
        /*if(cdadModifySVO.getBscAddrUpdateYn() != null && "Y".equals(cdadModifySVO.getBscAddrUpdateYn())) {
        	int updateCnt = 0;
            
            CustomerDeliveryAddressSVO basicSVO = new CustomerDeliveryAddressSVO();
            
            basicSVO.setCstId(cdadModifySVO.getCstId());
            
            defaultBasicAddr = findBasicDeliveryAddressDetail(basicSVO);
            
            if (defaultBasicAddr != null) {
            	CustomerDeliveryAddressDetailModifySVO basicUpdateSVO =  new CustomerDeliveryAddressDetailModifySVO(); 
            	
            	updateCnt += addressMapper.modifyBscAddrYnUse(cdadModifySVO);
            }
        }*/
        
        // 기본배송지로 등록을 체크한경우 기본배송지 조회 (999999,999998도 함께 조회)
        if (CodeConstants.YN_Y.equals(cdadModifySVO.getBscAddrYn())) {
        	CustomerDeliveryAddressSVO basicSVO = new CustomerDeliveryAddressSVO();
            basicSVO.setCstId(cdadModifySVO.getCstId());
            basicSVO.setGabegeYn("Y");
            defaultBasicAddr = findBasicDeliveryAddressDetail(basicSVO);
        }
        
        if (defaultAddr != null) {
            CustomerDeliveryAddressDetailRemoveSVO customerDeliveryAddressDetailRemoveSVO =
                    new CustomerDeliveryAddressDetailRemoveSVO();

            customerDeliveryAddressDetailRemoveSVO.setCstDlvAddrId(defaultAddr.getCstDlvAddrId());
            customerDeliveryAddressDetailRemoveSVO.setMdfprId(defaultAddr.getMdfprId());
            customerDeliveryAddressDetailRemoveSVO.setBscAddrYn("N");
            
            // KSHOPSR-16601 이름, 전화번호 마스킹 된 상태라면 기존 정보 조회
            if (StringUtil.isNotEmpty(cdadModifySVO.getCngNm()) && cdadModifySVO.getCngNm().contains("*")) {
            	cdadModifySVO.setCngNm(defaultAddr.getCngNm());
            }
            
            if (StringUtil.isNotEmpty(cdadModifySVO.getCngMblTelno()) && cdadModifySVO.getCngMblTelno().contains("*")) {
            	// 기본배송지로 등록을 체크한경우
                // 20280826 정책 변경으로 기본배송지 번호 변경 가능
//            	if ("Y".equals(cdadModifySVO.getBscAddrYn())) {
//            		if (defaultBasicAddr == null) {
//            			 LOG.info("회원 주문 배송지 수정 오류");
//            	         throw new RestException("500", "회원 주문 배송지 수정 오류(기본배송지 등록 오류)");
//            		}
//
//            		cdadModifySVO.setCngMblTelno(defaultBasicAddr.getCngMblTelno());
//                	cdadModifySVO.setCngMblIfyTelno(defaultBasicAddr.getCngMblIfyTelno());
//                	cdadModifySVO.setCngMblTelofTelNo(defaultBasicAddr.getCngMblTelofTelNo());
//                	cdadModifySVO.setCngMblEchTelNo(defaultBasicAddr.getCngMblEchTelNo());
//            	} else {
            		cdadModifySVO.setCngMblTelno(defaultAddr.getCngMblTelno());
                	cdadModifySVO.setCngMblIfyTelno(defaultAddr.getCngMblIfyTelno());
                	cdadModifySVO.setCngMblTelofTelNo(defaultAddr.getCngMblTelofTelNo());
                	cdadModifySVO.setCngMblEchTelNo(defaultAddr.getCngMblEchTelNo());
//            	}
            }
            
            // KSHOPSR-16601 배송지 수정시  주소 변경이 없는경우(마스킹존재)기존 정보 조회(배송지 수정여부 상관없이 마스킹여부로만 판단)
            // updateAddrCheck는  API 호출시 전달안해도 되는데 소스수정일정 촉박으로 그냥 냅둠.. 
//            if (CodeConstants.YN_N.equals(cdadModifySVO.getUpdateAddrCheck())
//            		&& cdadModifySVO.getInputDtlAddr().contains("*")
//            	) {
            if (cdadModifySVO.getInputDtlAddr().contains("*")) {
            	
            	cdadModifySVO.setInputZipNo(defaultAddr.getInputZipNo());
            	cdadModifySVO.setInputBscAddr(defaultAddr.getInputBscAddr());
            	cdadModifySVO.setInputDtlAddr(defaultAddr.getInputDtlAddr());
            	
            	cdadModifySVO.setRnmZipNo(defaultAddr.getRnmZipNo());
            	cdadModifySVO.setRnmBscAddr(defaultAddr.getRnmBscAddr());
            	cdadModifySVO.setRnmDtlAddr(defaultAddr.getRnmDtlAddr());
            	
            	cdadModifySVO.setLnmZipNo(defaultAddr.getLnmZipNo());
            	cdadModifySVO.setLnmBscAddr(defaultAddr.getLnmBscAddr());
            	cdadModifySVO.setLnmDtlAddr(defaultAddr.getLnmDtlAddr());
            	
            	cdadModifySVO.setZipNo(defaultAddr.getInputZipNo());
            	cdadModifySVO.setDlvBscAddr(defaultAddr.getDlvBscAddr());
            	cdadModifySVO.setDlvDtlAddr(defaultAddr.getDlvDtlAddr());
            	
            	cdadModifySVO.setWhlAddr(defaultAddr.getInputBscAddr() + defaultAddr.getInputDtlAddr());
            }
            
            LOG.info(">>>>>입력받은값(마지막 주소까지 변경후):{}", cdadModifySVO.toString());
            
            // 마스킹된 정보가 존재할경우 오류 처리 
            boolean	addrMaskingYn = chkAddrMaskingYn(cdadModifySVO);    // 배송정보에 특수문자 포함여부 확인
            
            if(addrMaskingYn) {
            	LOG.info("회원 주문 배송지 수정 오류");
   	         	throw new RestException("500", "회원 주문 배송지 수정 오류(기본배송지 등록 오류)");
            }
            
            if (removeDeliveryAddresstDetail(customerDeliveryAddressDetailRemoveSVO)) {
                // 전배송주소일련번호 입력
                cdadModifySVO.setBfrDlvAddrId(defaultAddr.getCstDlvAddrId());
                
                addDeliveryAddresstDetail(cdadModifySVO);
            
                // 기본 배송지로 고객 전화번호 / 핸드폰 번호 삭제 후 insert
                if ("Y".contentEquals(cdadModifySVO.getUseYn()) && 
                        "Y".contentEquals(cdadModifySVO.getBscAddrYn())) {
                    
                    // 기존 연락처 삭제 
                    custService.deleteCustomerTelno(cdadModifySVO.getCstId());
                    
                    // 업데이트 된 회원 정보로 저장
                    if (!CommonUtil.nvl(cdadModifySVO.getCngTelno()).contentEquals("")) {
                        
                        CustomerTelNoSVO        custTelSVO      = new CustomerTelNoSVO();
                        
                        BeanUtils.copyProperties(cdadModifySVO, custTelSVO);
                        custTelSVO.setPhoneNo(cdadModifySVO.getCngTelno());
                        custTelSVO.setCustId(cdadModifySVO.getCstId());
                        
                        custService.insertCustomerTelno(custTelSVO);
                        /*custService.insertCustomerTelno(cdadModifySVO.getCstId(), cdadModifySVO.getWebMmrId(), cdadModifySVO.getCngTelno());*/
                    }
                    
                    if (!CommonUtil.nvl(cdadModifySVO.getCngMblTelno()).contentEquals("")) {
                        CustomerTelNoSVO        custTelSVO      = new CustomerTelNoSVO();
                        
                        BeanUtils.copyProperties(cdadModifySVO, custTelSVO);
                        custTelSVO.setPhoneNo(cdadModifySVO.getCngMblTelno());
                        custTelSVO.setCustId(cdadModifySVO.getCstId());
                        
                        // 중복 데이터 들어가지 않도록 수정
                        if (CommonUtil.nvl(cdadModifySVO.getCngTelno()).contentEquals("") || !cdadModifySVO.getCngMblTelno().equals(cdadModifySVO.getCngTelno())) {
                            custService.insertCustomerTelno(custTelSVO);
                        }
                        
                        /* custService.insertCustomerTelno(cdadModifySVO.getCstId(), cdadModifySVO.getWebMmrId(), cdadModifySVO.getCngMblTelno());*/
                    }
                }

                state = true;
            } else {
                LOG.info("회원 주문 배송지 수정 오류");
                throw new RestException("500", "회원 주문 배송지 수정 오류");
            }
        }
        return state;
    }

    @Override
    public boolean modifyOrderDeliveryAddress(
            OrderDeliveryAddressModifySVO orderDeliveryAddressModifySVO) throws RestException {
        boolean state = false;

        if (orderDeliveryAddressModifySVO.isNewAddress()) {
            state = addressMapper.insertDeliveryAddresstDetail(orderDeliveryAddressModifySVO) > 0;
        } else {
            state = true;
        }

        if (state) {
            int updateCnt = 0;
            for (OrderDetailAddressIdSVO orderDetailAddressIdSVO : orderDeliveryAddressModifySVO
                    .getOrderDetailAddressIdSVOList()) {
                orderDetailAddressIdSVO
                        .setCstDlvAddrId(orderDeliveryAddressModifySVO.getCstDlvAddrId());
                orderDetailAddressIdSVO.setMdfprId(orderDeliveryAddressModifySVO.getMdfprId());

                updateCnt += addressMapper.updateOrderDeliveryAddress(orderDetailAddressIdSVO);
            }
            /**
             * todo 우선 주석 처리 한다. 주문 테이블 확인 될때까지 주소지 변경시 주문상태 값도 확인해야 한다. if
             * (orderDeliveryAddressModifySVO.getOrderDetailAddressIdSVOList().size() != updateCnt)
             * { LOG.info("회원 주문 배송지 수정 오류"); throw new RestException("500", "회원 주문 배송지 수정 오류"); }
             */
        } else {
            LOG.info("회원 주문 배송지 수정 오류");
            throw new RestException("500", "회원 주문 배송지 수정 오류");
        }

        return state;
    }

    @Override
    public boolean removeDeliveryAddresstDetail(
            CustomerDeliveryAddressDetailRemoveSVO customerDeliveryAddressDetailRemoveSVO) {
        return addressMapper
                .deleteDeliveryAddresstDetail(customerDeliveryAddressDetailRemoveSVO) > 0;
    }

    @SuppressWarnings({"unchecked"})
    public SearchAddrRVO getSearchAddress(SearchAddrSVO searchAddrSVO) throws RestException {
    	
        SearchAddrRVO searchAddrRVO = new SearchAddrRVO();

        RestResponse<SearchAddrRVO> responseResult = new RestResponse<SearchAddrRVO>();
        String firstUrl = emtcGWUrl + "/cust/address/searchAddressJuso";

        responseResult = (RestResponse<SearchAddrRVO>) restUtil.sendPOSTRestFul(
                firstUrl, searchAddrSVO, RestResponse.class, restUtil.getHeader()
        ).getBody();
        
        if(responseResult.getResultCode().equals(HttpStatus.OK.toString())) {
            searchAddrRVO = objectMapper.convertValue(responseResult.getData(), SearchAddrRVO.class);
        }else {
            throw new RestException(responseResult.getResultCode(), responseResult.getResultMessage());
        }
        
        return searchAddrRVO;
    }
    
    /* 제휴사 주문 배송지 조회 */
    @Override
    public AllianceSearchAddrRVO getAllianceDlvInfo(AllianceSearchAddrSVO allianceSearchAddrSVO) {
        return addressMapper.getAllianceDlvInfo(allianceSearchAddrSVO);
    }
    
    /* 제휴사 주문 배송지 변경 */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public AllianceModifyAddrRVO modifyAllianceDlvInfo(String orderNo, AllianceModifyAddrSVO allianceModifyAddrSVO) throws RestException {
        AllianceModifyAddrRVO rvo = new AllianceModifyAddrRVO();
        String mediaType = "JOIN";
        String cstId = addressMapper.getAllianceCustId(orderNo); //제휴사 배송지 변경 시 고객ID조회
        if (cstId != null && !cstId.equals("")) {
            String alliance = allianceModifyAddrSVO.getAlliance();
            String custName = "";
            SimpleDateFormat formatter = new SimpleDateFormat ( "yyMMdd", Locale.KOREA ); 
            Date currentTime = new Date(); 
            String dTime = formatter.format (currentTime);
            
            if("AUCTION".equals(alliance)) {
                custName = "Auction" + "회원" + dTime;
            } else if("GMARKET".equals(alliance)) {
                custName = "Gmarket" + "회원" + dTime;
            } else if("11ST".equals(alliance)) {
                custName = "11st" + "회원" + dTime;
            } else if("LOTTEON".equals(alliance)) {
                custName = "롯데On" + "회원" + dTime;
            } else if("CAFE24".equals(alliance)) {
            	custName = "카페24" + "회원" + dTime; 
            } else if("NAVER".equals(alliance)) {
            	custName = "Naver" + "회원" + dTime;   //카페24 - 네이버스토어
            } else if("KAKAO".equals(alliance)) {
            	custName = "Kakao" + "회원" + dTime;   //카페24 - 카카오톡
            }  else if("QUEENIT".equals(alliance) || "QUEENIT_API".equals(alliance)) {
            	custName = "Queenit" + "회원" + dTime; // 카페24 - 퀸잇, QUEENIT_API : 퀸잇 직접연동 추가
            }else if("INTERPARK".equals(alliance)) {
            	custName = "인터파크" + "회원" + dTime;
            } else if("KDEAL".equals(alliance)) {
                custName = "Kdeal" + "회원" + dTime;
            } else if("MADLAN".equals(alliance)) {
                    custName = "Madlan" + "회원" + dTime;
            } else {
                custName = "Coupang" + "회원" + dTime;
            }
            
            Map<String, Object> insertAddrMap = new HashMap<String, Object>();
            insertAddrMap.put("cstId", cstId);
            insertAddrMap.put("cngNm", custName);
            insertAddrMap.put("cngTelno", allianceModifyAddrSVO.getPhoneNo1() + allianceModifyAddrSVO.getPhoneNo2() + allianceModifyAddrSVO.getPhoneNo3());
            insertAddrMap.put("cngArTelno", allianceModifyAddrSVO.getPhoneNo1());
            insertAddrMap.put("cngTelofTelno", allianceModifyAddrSVO.getPhoneNo2());
            insertAddrMap.put("cngEchTelno", allianceModifyAddrSVO.getPhoneNo3());
            insertAddrMap.put("cngMblTelno", allianceModifyAddrSVO.getPhoneNo1() + allianceModifyAddrSVO.getPhoneNo2() + allianceModifyAddrSVO.getPhoneNo3());
            insertAddrMap.put("cngMblIfyTelno", allianceModifyAddrSVO.getPhoneNo1());
            insertAddrMap.put("cngMblTelofTelNo", allianceModifyAddrSVO.getPhoneNo2());
            insertAddrMap.put("cngMblEchTelNo", allianceModifyAddrSVO.getPhoneNo3());
            insertAddrMap.put("inputZipNo", allianceModifyAddrSVO.getPostNo());
            insertAddrMap.put("inputBscAddr", allianceModifyAddrSVO.getAddr2());
            if("".equals(allianceModifyAddrSVO.getBldName()) || null == allianceModifyAddrSVO.getBldName()) {
                insertAddrMap.put("inputDtlAddr", allianceModifyAddrSVO.getAddr3());
            }else{
                insertAddrMap.put("inputDtlAddr", "(" + allianceModifyAddrSVO.getBldName() + ")" + allianceModifyAddrSVO.getAddr3());
            }
            insertAddrMap.put("whlAddr", allianceModifyAddrSVO.getAddr1());
            insertAddrMap.put("zipNo", allianceModifyAddrSVO.getPostNo());
            insertAddrMap.put("dlvBscAddr", allianceModifyAddrSVO.getAddr2());
            insertAddrMap.put("dlvDtlAddr", allianceModifyAddrSVO.getAddr3());
            insertAddrMap.put("whlAddr", allianceModifyAddrSVO.getAddr1());
            insertAddrMap.put("instprId", mediaType);
            insertAddrMap.put("mdfprId", mediaType);
            
            addressMapper.modifyReceiverNotUse(insertAddrMap); //기존의 기본이 아닌 배송지를 사용안함으로 변경
            
            if(addressMapper.modifyAllianceDlvInfo(insertAddrMap) > 0) {
                rvo.setResult("success");
                rvo.setCode("200");
                rvo.setMessage("주소변경에 성공하였습니다.");
                rvo.setCustNo(cstId);
                rvo.setOrderNo(orderNo);
                rvo.setAddr(allianceModifyAddrSVO.getAddr1());
            }
        }else{
            rvo.setResult("fail");
            rvo.setCode("999");
            rvo.setMessage("고객의 배송지 정보 변경에 필요한 고객번호가 없습니다.");
        }
        
        return rvo;
    }
    
    /* 배송메시지 등록 */
    @Override
    public boolean addDlvMsgHsr(DlvMsgHsrAddSVO svo){
    	boolean state = false;
           if(svo.getDlvMsgCnn().contains(";")) {
        	   String[] dlvMsgCnns = svo.getDlvMsgCnn().split(";");
        	   	for(int i = 0 ; i< dlvMsgCnns.length; i++) {
        	   		svo.setDlvMsgCnn(dlvMsgCnns[i]);
        	   		svo.setCstId(svo.getCstId());

                    // KSHOPSR-4553 배송메시지 중 '(최근)' 문자열 제거
                    if(svo.getDlvMsgCnn() != null && svo.getDlvMsgCnn().startsWith("(최근) ")) {
                        svo.setDlvMsgCnn(svo.getDlvMsgCnn().substring(5));
                    }

                    // KSHOPSR-4932 최근 배송 메시지 노출 개선
                    if(StringUtil.isNotEmpty(svo.getDlvMsgCnn())) {
                        String recentDlvMsgCnn = addressMapper.getRecentDlvMsgHsr(svo.getCstId());
                        if(!svo.getDlvMsgCnn().equals(recentDlvMsgCnn) && !svo.getDlvMsgCnn().equals("배송메시지 선택")) {
                            state = addressMapper.insertDlvMsgHsr(svo) > 0;
                        }
                    }
        	   	}  
           } else {
               // KSHOPSR-4553 배송메시지 중 '(최근)' 문자열 제거
               if(svo.getDlvMsgCnn() != null && svo.getDlvMsgCnn().startsWith("(최근) ")) {
                   svo.setDlvMsgCnn(svo.getDlvMsgCnn().substring(5));
               }

               // KSHOPSR-4932 최근 배송 메시지 노출 개선
               if(StringUtil.isNotEmpty(svo.getDlvMsgCnn())) {
                   String recentDlvMsgCnn = addressMapper.getRecentDlvMsgHsr(svo.getCstId());
                   if(!svo.getDlvMsgCnn().equals(recentDlvMsgCnn) && !svo.getDlvMsgCnn().equals("배송메시지 선택")) {
                       state = addressMapper.insertDlvMsgHsr(svo) > 0;
                   }
               }
           }
        return state;
    }
    
    /* 배송메시지 조회 */
    @Override
    public PagingVO<DlvMsgHsrRVO> searchDlvMsgHsr(DlvMsgHsrSVO dlvMsgHsrSVO) throws RestException {

    	LOG.debug("searchDlvMsgHsr");

        // KSHOPSR-4553 최대 노출 20개 -> 5개
        dlvMsgHsrSVO.setCurrentPage(1);
        dlvMsgHsrSVO.setRowsPerList(5);
    	
    	PagingVO<DlvMsgHsrRVO> pagingVo = new PagingVO<>(dlvMsgHsrSVO, addressMapper.getDlvMsgHsrCnt(dlvMsgHsrSVO));
        
        List<DlvMsgHsrRVO> rvo = addressMapper.getDlvMsgHsrList(dlvMsgHsrSVO);
        
        if(rvo != null && rvo.size() > 0){
        	pagingVo.setList(rvo);
        }        
        
        return pagingVo;
    }
    
    /* 배송메시지 조회 */
    @Override
    public PagingVO<DlvMsgHsrRVO> searchDlvMsgHsrList(DlvMsgHsrSVO dlvMsgHsrSVO) throws RestException {
        
    	LOG.debug("searchDlvMsgHsrList");

        // KSHOPSR-4553 최대 노출 20개 -> 5개
        dlvMsgHsrSVO.setCurrentPage(1);
        dlvMsgHsrSVO.setRowsPerList(5);
    	
    	PagingVO<DlvMsgHsrRVO> pagingVo = new PagingVO<>(dlvMsgHsrSVO, addressMapper.getDlvMsgHsrCnt(dlvMsgHsrSVO));
        
        List<DlvMsgHsrRVO> rvo = addressMapper.getDlvMsgHsrExceptList(dlvMsgHsrSVO);
        
        pagingVo.setList(rvo);
        
        return pagingVo;
    }

    /* 배송메시지 등록 */
    @Override
    public boolean updateOrderDlvMsg(DlvMsgHsrAddSVO svo) {
        // KSHOPSR-4553 배송메시지 중 '(최근)' 문자열 제거
        if(svo.getDlvMsgCnn() != null && svo.getDlvMsgCnn().startsWith("(최근) ")) {
            svo.setDlvMsgCnn(svo.getDlvMsgCnn().substring(5));
        }
    	return addressMapper.updateOrderDlvMsg(svo) > 0;
    }
    
    //주문서 신규 배송지 추가시 조회값
    @Override
    public CustomerDeliveryAddressDetailRVO getMyDeliveryAddInsWithCustInfoTelNo(CustomerDeliveryAddressSVO customerDeliveryAddressSVO) {
        CustomerDeliveryAddressDetailRVO rvo = addressMapper.selectBasicDeliveryAddressDetail(customerDeliveryAddressSVO);
        if (rvo == null) {  //조회된 정보가 없으면 (조회할 전화번호가 없으면 마이페이지 표출 기본 전화번호 조회)
            rvo = addressMapper.selectCustInfoTelNo(customerDeliveryAddressSVO);
        }
        return rvo;
    }
    
    // 고객 전화번호 조회 추가 2021-01-18 by Andrew Kim
    @Override
    public String getTelno(Map<String, Object> paramMap) {
    	String result = "";
    	
    	result = addressMapper.getTelno(paramMap);
    	
    	return result;
    }

    /**
     * 배송정보에 특수문자 포함여부 확인
     * @author Andrew Kim
     * @since 2021.06.28
     * @param rvo
     * @return
     */
    public boolean chkAddrUseYn(CustomerDeliveryAddressDetailRVO rvo) throws IllegalAccessException {
        boolean result = false;
        StringBuilder sb = new StringBuilder();

        if(null != rvo) {
            for(Field field : rvo.getClass().getDeclaredFields()) {
                field.setAccessible(true);
                Object value = field.get(rvo);
                sb.append(value);
            }

            if(!sb.toString().contains(("*"))) {
                result = true;
            }
        }

        return result;
    }
    
    /**
     * 배송정보에 특수문자 포함여부 확인(Object Type)
     * @param rvo
     * @return
     */
    public boolean chkAddrMaskingYn(Object vo) {
        boolean result = true;
        StringBuilder sb = new StringBuilder();

        try {
        	if(null != vo) {
                for(Field field : vo.getClass().getDeclaredFields()) {
                    field.setAccessible(true);
                    Object value = field.get(vo);
                    
                    if (value instanceof String) {
                        sb.append((String) value);
                    }
                }

                if(!sb.toString().contains(("*"))) {
                    result = false;
                }
            }
        } catch (Exception e) {
            return true;
        }
        
        return result;
    }
}
