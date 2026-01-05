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

package com.kth.nkshop.emc.cstord.web.controller.api;

import java.io.UnsupportedEncodingException;
import java.net.MalformedURLException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * [class 설명] 
 *
 * @author sehun
 * @since 2019. 9. 16.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 9. 16.    sehun        최초작성
 *      </pre>
 */
@RestController("OrdCustomerCenterAPIController")
@RequestMapping(value = "/web/api/custCenter")
@Api(value = "/web/api/custCenter", description = "custCenter")
public class CustomerCenterAPIController {

    private static final Logger LOG = LoggerFactory.getLogger(CustomerCenterAPIController.class);
    
    @Value("${file.download.path}")
    private String filePath;
    @Value("${img.download.path}")
    private String imgPath;
    
    @ApiOperation(value = "공지사항 다운로드", notes = "공지사항 첨부파일을 다운로드합니다.", response = byte.class)
    @RequestMapping(value = "/fileDownload", method = RequestMethod.GET, produces = MediaType.TEXT_PLAIN_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "다운로드", response = byte.class)
    })
    @ResponseBody
    public ResponseEntity<Resource> downloadNotice(HttpServletRequest request) throws RestException, UnsupportedEncodingException {
        String path = CommonUtil.nvl(request.getParameter("attFlPtNm"));
        if(path.startsWith("/d2")) {
            path = path.substring(path.indexOf("/d2")+3, path.length());
        }
        String fileName = CommonUtil.nvl(request.getParameter("attFlNm"));
        String realFileName = CommonUtil.nvl(request.getParameter("sourcFlNm"));
        StringBuilder sb = new StringBuilder();
        if(fileName.substring(fileName.lastIndexOf(".")).equals(".png") || fileName.substring(fileName.lastIndexOf(".")).equals(".jpg") || fileName.substring(fileName.lastIndexOf(".")).equals(".jpeg")) {
            sb.append(imgPath);
        } else {
            sb.append(filePath);
        }
        sb.append(path);
        
        LOG.debug("fileurl:" + sb.toString());
        
        Path fileStorageLocation = Paths.get(sb.toString()).toAbsolutePath().normalize();
        Path filePath = fileStorageLocation.resolve(fileName).normalize();
        
        if (!filePath.toFile().isFile()) {
            throw new RestException(HttpStatus.NOT_FOUND, "not found");
        }
        
        Resource resource;
        try {
            resource = new UrlResource(filePath.toUri());
        } catch (MalformedURLException e) {
            throw new RestException(HttpStatus.BAD_REQUEST, "bad request");
        }

        String contentType = "application/octet-stream";

        // ASCII 안전한 fallback 이름 (필요하면 파일명 변경 가능)
        String asciiFallback = "download";

        // realFileName을 UTF-8 URL 인코딩, 공백은 %20 으로 대체
        String encodedFileName = URLEncoder.encode(realFileName, String.valueOf(StandardCharsets.UTF_8))
                .replaceAll("\\+", "%20");

        // Content-Disposition 헤더에 filename 과 filename* 모두 넣기
        String contentDisposition = String.format(
                "attachment; filename=\"%s\"; filename*=UTF-8''%s",
                asciiFallback,
                encodedFileName
        );

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition)
                .body(resource);
    }

}
