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
package com.kth.nkshop.emc.cstord.web.dto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 클래스에 대한 상세 설명
 *
 * @author xxxx팀 tanine
 * @since 2025. 5. 21.
 * @version 
 * @see
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일             수정자     수정내용
 * ----------         ------   -------------------
 * 2025. 5. 21.      tanine   최초 생성
 * </pre>
 */
@Getter
@Setter
public class SrClsDto {

	@ApiModelProperty(value = "1:1문의 대분류 ID", position=1)
	private String SrLclsId;
	@ApiModelProperty(value = "1:1문의 중분류 ID", position=2)
	private String SrMclsId;
	@ApiModelProperty(value = "1:1문의 중분류 명", position=3)
	private String SrClsNm;
	@ApiModelProperty(value = "1:1문의 소분류 ID", position=4)
	private String SrSclsId;
	@ApiModelProperty(value = "1:1문의 소분류 명", position=5)
	private String SrSclsNm;
}
