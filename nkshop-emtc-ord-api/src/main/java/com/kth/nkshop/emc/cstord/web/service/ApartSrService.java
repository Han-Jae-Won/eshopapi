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
package com.kth.nkshop.emc.cstord.web.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.apart.sr.SrProofSVO;
import com.kth.nkshop.emtc.domain.common.FileStorageEntity;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import org.springframework.web.multipart.MultipartFile;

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
public interface ApartSrService {

	boolean isNotExist(SrProofSVO svo) throws RestException;
	boolean isRegistered(SrProofSVO svo) throws RestException;
	boolean isExpired(SrProofSVO svo) throws RestException;

	RestResponse<?> addAttachproof(SrProofSVO svo) throws RestException;
	FileStorageEntity storeFile(MultipartFile file);
	void deleteFile(String targetFilePath);
	
}
