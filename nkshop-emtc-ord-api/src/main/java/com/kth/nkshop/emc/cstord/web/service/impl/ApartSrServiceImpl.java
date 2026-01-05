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

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.FileStorageException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.cstord.web.service.ApartSrService;
import com.kth.nkshop.emtc.domain.apart.sr.AttachFileSVO;
import com.kth.nkshop.emtc.domain.apart.sr.SrProofSVO;
import com.kth.nkshop.emtc.domain.common.FileStorageEntity;
import com.kth.nkshop.emtc.domain.common.ResponseMsg;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.SecureRandom;
import java.util.*;
import java.util.regex.Pattern;

/**
 * [class 설명]
 *
 * @author 20130077
 * @since 2024.06.04
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2024.06.04    20130077        최초작성
 *      </pre>
 */
@Service("OrdApartSrServiceImpl")
public class ApartSrServiceImpl implements ApartSrService {
    private static final Logger LOG = LoggerFactory.getLogger(ApartSrServiceImpl.class);

    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;

    /* BO Api 호출 URL */
    @Value("${api.bo.was.url}")
    private String boWasUrl;

	/* 허용된 업로드파일 확장자 */
	@Value("${uploadfile.allowed.ext}")
	private String allowedExtension;

	/* 고객증빙자료 평문 파일 업로드 경로 */
	@Value("${sr.file.upload-dir}")
	private String uploadDir;

	private Set<PosixFilePermission> permission = PosixFilePermissions.fromString("rwxr-x---");    

    private final ObjectMapper objectMapper = new ObjectMapper();

	@Override
	public boolean isNotExist(SrProofSVO svo) throws RestException {
		boolean isNotExist = true;
		RestResponse<Boolean> restResp = null;
		try {
			restResp = (RestResponse<Boolean>) restUtil
					.sendPOSTRestFul(ordApiUrl + "/apart/sr/isNotExist", svo, RestResponse.class, restUtil.getHeader()).getBody();

			isNotExist = objectMapper.convertValue(restResp.getData(), new TypeReference<Boolean>() {});
		} catch (Exception e) {
			throw new RestException(e.getMessage());
		}

		return isNotExist;
	}

	@Override
	public boolean isRegistered(SrProofSVO svo) throws RestException {
		boolean isRegistered = true;
		RestResponse<Boolean> restResp = null;
		try {
			restResp = (RestResponse<Boolean>) restUtil
					.sendPOSTRestFul(ordApiUrl + "/apart/sr/isRegistered", svo, RestResponse.class, restUtil.getHeader()).getBody();

			isRegistered = objectMapper.convertValue(restResp.getData(), new TypeReference<Boolean>() {});
		} catch (Exception e) {
			throw new RestException(e.getMessage());
		}

		return isRegistered;
	}

	@Override
	public boolean isExpired(SrProofSVO svo) throws RestException {
		boolean isExpired = true;
		RestResponse<Boolean> restResp = null;
		try {
			restResp = (RestResponse<Boolean>) restUtil
					.sendPOSTRestFul(ordApiUrl + "/apart/sr/isExpired", svo, RestResponse.class, restUtil.getHeader()).getBody();

			isExpired = objectMapper.convertValue(restResp.getData(), new TypeReference<Boolean>() {});
		} catch (Exception e) {
			throw new RestException(e.getMessage());
		}

		return isExpired;
	}
	
	@Override
	public FileStorageEntity storeFile(MultipartFile file) {
		Path fileStorageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();

		FileStorageEntity entity = new FileStorageEntity();
		String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());
		String[] divideFileName = StringUtils.cleanPath(file.getOriginalFilename()).split(Pattern.quote("."));

		String fileName = String.valueOf(new SecureRandom().nextInt(1000000000) + 1000000000);
		String fileExtension = divideFileName[divideFileName.length -1];

		try {
			if(originalFileName.contains("..")) {
				throw new FileStorageException("Filename contains invalid path sequence " + fileName);
			}

			if(allowedExtension.indexOf(fileExtension.toLowerCase()) < 0) {
				throw new FileStorageException("File extension contains invalid " + fileExtension);
			}

			Path targetLocation = fileStorageLocation.resolve(fileName + "." + fileExtension);
			Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
			Files.setPosixFilePermissions(targetLocation, this.permission);

			entity.setFileName(fileName);
			entity.setFileExtension(fileExtension);
			entity.setUploadUrlAddress(fileStorageLocation.toString());
			
			return entity;
		} catch(IOException ex) {
			throw new FileStorageException("Could not store file " + fileName + " Please try again!", ex);
		}
	}

	@Override
	public void deleteFile(String targetFilePath) {
		try {
			Files.delete(Paths.get(targetFilePath));
		} catch (IOException ex) {
			LOG.error("Could not delete SR file : " + targetFilePath);
		}
	}

	@Override
	public RestResponse<?> addAttachproof(SrProofSVO svo) throws RestException {
		RestResponse<?> restResponse = new RestResponse<>();
		
		try {
			Map<String, Object> paramMap = new HashMap<>();
			List fileList = new ArrayList<>();

			paramMap.put("sr_id", svo.getSrId());
			paramMap.put("att_file_comment", svo.getComment());
			
			for(AttachFileSVO attachFileSVO : svo.getFileList()) {
				Map<String, Object> fileMap = new HashMap<>();
				fileMap.put("filename", attachFileSVO.getFileName());
				fileMap.put("filepath", attachFileSVO.getFilePath());
				fileList.add(fileMap);
			}

			paramMap.put("list", fileList);

			LOG.info("request cstAttFile : " + paramMap);

			ResponseMsg responseMsg = ((ResponseEntity<ResponseMsg>)restUtil.sendPOSTRestFul(boWasUrl + "/app/customer/srr/counselHandling/cstAttFile", paramMap, ResponseMsg.class)).getBody();
			
			if("200".equals(responseMsg.getCode())) {
				restResponse.setResultCode("200");
			} else {
				restResponse.setResultCode("500");
			}
			
			LOG.info("response cstAttFile : " + responseMsg.getCode() + ", " + responseMsg.getMessage());
			
			return restResponse;
		} catch (Exception e) {
			LOG.error(e.toString(), e.fillInStackTrace()); 
			restResponse.setResultCode("500");
		}

		return restResponse;
	}
}
