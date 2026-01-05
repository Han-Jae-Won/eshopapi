package com.kth.nkshop.emc.cstord.web.controller.emc;

import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.cstord.web.controller.CustOrdDefaultEMCController;
import com.kth.nkshop.emc.cstord.web.service.ApartSrService;
import com.kth.nkshop.emtc.domain.apart.sr.AttachFileSVO;
import com.kth.nkshop.emtc.domain.apart.sr.AttachProofRVO;
import com.kth.nkshop.emtc.domain.apart.sr.AttachProofStatus;
import com.kth.nkshop.emtc.domain.apart.sr.SrProofSVO;
import com.kth.nkshop.emtc.domain.common.FileStorageEntity;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import javax.servlet.http.HttpServletRequest;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@RestController("OrdApartSrEMCController")
@RequestMapping(value = "/web/emc/apart/sr")
public class ApartSrEMCController extends CustOrdDefaultEMCController {
    private static final Logger LOG = LoggerFactory.getLogger(ApartSrEMCController.class);

    @Autowired
    ApartSrService apartSrService;

    @Autowired
    protected Aes256Cipher aes256Cipher;

    @ApiOperation(value = "증빙자료 등록 상태 조회", notes = "증빙자료 등록 상태를 조회합니다.", response =  AttachProofRVO.class)
    @RequestMapping(value = "/attachproof", method = RequestMethod.GET)
    @ApiResponses({
            @ApiResponse(code = 200, message = "증빙자료 등록 상태 조회", response = AttachProofRVO.class)
    })
    public RestResponse<AttachProofRVO> attachproof(HttpServletRequest request) throws RestException {
        RestResponse<AttachProofRVO> restResponse = new RestResponse<>();
        AttachProofRVO rvo = new AttachProofRVO(); // srId와 증빙 자료 등록 상태를 반환하는 객체

        if(StringUtils.isEmpty(request.getParameter("SR_ID"))) {
            // 상담번호가 URL 파라미터에 누락된 경우 에러처리
            rvo.setAttachProofStatus(AttachProofStatus.SR_ID_NOT_EXIST.getMessage());

            restResponse.setResultCode(HttpStatus.BAD_REQUEST.toString());
            restResponse.setResultMessage("상담 내역이 존재하지 않습니다");
            restResponse.setData(rvo);

            return restResponse;
        }
        // SR_ID = 상담 번호
        String encSrId = request.getParameter("SR_ID");
        String decSrId = null;
        SrProofSVO svo = new SrProofSVO();

        // 상담 번호 복호화
        try {
            encSrId = URLDecoder.decode(encSrId, StandardCharsets.UTF_8.toString());
            encSrId = encSrId.replaceAll(" ", "+");
            decSrId = aes256Cipher.decrypt(encSrId);
            svo.setSrId(decSrId);
        } catch (Exception e) { // 상담 번호 복호화 실패
            LOG.error(e.getMessage(), e.fillInStackTrace());

            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("상담번호 복호화에 실패했습니다.");
            return restResponse;
        }
        LOG.info("SR_ID 암호화 값 : {}, SR_ID 복호화 값: {}", encSrId, decSrId);

        restResponse.setResultCode(HttpStatus.OK.toString());
        // 상담 내역 미존재
        if(apartSrService.isNotExist(svo)) {
            rvo.setAttachProofStatus(AttachProofStatus.SR_ID_NOT_EXIST.getMessage());

            restResponse.setResultMessage("상담 내역이 존재하지 않습니다.");
            restResponse.setData(rvo);

            return restResponse;
        }

        // 사진 등록 완료 시
        if(apartSrService.isRegistered(svo)) {
            rvo.setAttachProofStatus(AttachProofStatus.ATTACH_PROOF_ADD_COMPLETE.getMessage());

            restResponse.setResultMessage("증빙 자료 등록이 정상적으로 처리되었습니다.");
            restResponse.setData(rvo);

            return restResponse;
        }
        // 사진 등록 기한 만료 시
        if(apartSrService.isExpired(svo)) {
            rvo.setAttachProofStatus(AttachProofStatus.ATTACH_PROOF_EXPIRED.getMessage());

            restResponse.setResultMessage("증빙 자료 등록 유효기간이 만료되었습니다.");
            restResponse.setData(rvo);

            return restResponse;
        }

        // 사진 등록 필요 (상담 번호 유효, 유효 기간 2일 이내, 증빙 자료 등록 이력 없음)
        try {
            rvo.setSrId(URLEncoder.encode(encSrId, StandardCharsets.UTF_8.toString())); // 증빙 자료 등록(addAttachproof)에만 srId가 필요, 나머지 경우엔 필요하지 않음
            rvo.setAttachProofStatus(AttachProofStatus.ATTACH_PROOF_ADD_INCOMPLETE.getMessage());
        } catch (Exception e) {
            // 증빙 자료 등록 가능하나 인코딩 과정에서 예외 발생
            LOG.error(e.getMessage(), e.fillInStackTrace());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "상담 번호 인코딩 오류가 발생했습니다.");
        }
        restResponse.setResultMessage("증빙 자료 등록이 가능합니다.");
        restResponse.setData(rvo);

        return restResponse;
    }

    // 고객 상담 증빙자료 등록 api
    @ApiOperation(value = "증빙자료 등록", notes = "증빙자료를 등록합니다", response = RestResponse.class)
    @RequestMapping(value = "/addAttachproof")
    @ResponseBody
    @ApiResponses({
            @ApiResponse(code = 200, message = "고객 증빙자료 등록", response = RestResponse.class)
    })
    public RestResponse<?> addAttachproof(MultipartHttpServletRequest request) throws RestException {
        RestResponse<?> restResponse = new RestResponse<>();
        SrProofSVO svo = new SrProofSVO();
        String encSrId = request.getParameter("srId");
        String decSrId = null;
        try {
            encSrId = URLDecoder.decode(encSrId, "UTF-8");
            encSrId = encSrId.replaceAll(" ", "+");
            decSrId = aes256Cipher.decrypt(encSrId);
            svo.setSrId(decSrId);
            svo.setComment(request.getParameter("comment"));
        } catch (Exception e) {
            // SR_ID 복호화 실패 시
            LOG.error(e.getMessage(), e.fillInStackTrace());

            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

        try {
            restResponse.setResultCode(HttpStatus.OK.toString());
            if(apartSrService.isNotExist(svo)) {
                restResponse.setResultMessage(AttachProofStatus.SR_ID_NOT_EXIST.getMessage());
                return restResponse;
            }

            if(apartSrService.isRegistered(svo)) {
                restResponse.setResultMessage(AttachProofStatus.ATTACH_PROOF_ADD_COMPLETE.getMessage());
                return restResponse;
            }

            if(apartSrService.isExpired(svo)) {
                restResponse.setResultMessage(AttachProofStatus.ATTACH_PROOF_EXPIRED.getMessage());
                return restResponse;
            }
        } catch (RestException e) {
            // 예외 오류 처리
            LOG.error(e.getMessage(), e.fillInStackTrace());

            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

        List<MultipartFile> files = request.getFiles("input_files");
        List<AttachFileSVO> list = new ArrayList<AttachFileSVO>();

        if(files.size() > 0 && files != null) {
            for(MultipartFile file : files) {
                if(file.getSize() < 1) {
                    continue;
                }

                FileStorageEntity fileEntity = apartSrService.storeFile(file);
                AttachFileSVO attachFileSVO = new AttachFileSVO();

                attachFileSVO.setFileName(fileEntity.getFileName() + "." + fileEntity.getFileExtension());
                attachFileSVO.setFilePath(fileEntity.getUploadUrlAddress());
                attachFileSVO.setFile(file);
                list.add(attachFileSVO);

                LOG.info("SR uploaded file : " + fileEntity.getUploadUrlAddress() + "/" + fileEntity.getFileName() + "." + fileEntity.getFileExtension());
            }
            svo.setFileList(list);
        }

        try {
            restResponse = apartSrService.addAttachproof(svo);

            if (!"200".equals(restResponse.getResultCode())) {
                for (AttachFileSVO attachFileSVO : list) {
                    LOG.info("SR deleted file : " + attachFileSVO.getFilePath() + "/" + attachFileSVO.getFileName());
                    if(StringUtils.isNotEmpty(attachFileSVO.getFilePath()) && StringUtils.isNotEmpty(attachFileSVO.getFileName())) {
                        apartSrService.deleteFile(attachFileSVO.getFilePath() + "/" + attachFileSVO.getFileName());
                    }
                }
                restResponse.setResultMessage("증빙 자료 등록 중 오류가 발생했습니다.");
            } else {
                restResponse.setResultMessage("정상적으로 처리되었습니다.");
            }
        } catch(Exception e) {
            LOG.error(e.toString(), e.fillInStackTrace());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

        return restResponse;
    }
/*미사용 삭제
    @RequestMapping(value = "/completedAttachproof")
    public RestResponse<String> completedAttachProof(HttpServletRequest request) throws ViewException {

        RestResponse<String> restResponse = new RestResponse<>();

        restResponse.setResultCode(HttpStatus.OK.toString());
        restResponse.setResultMessage("사진 등록이 정상적으로 처리되었습니다.");
        restResponse.setData(AttachProofStatus.ATTACH_PROOF_ADD_COMPLETE.getMessage());

        return restResponse;
    }

    @RequestMapping(value = "/expiredAttachproof")
    public RestResponse<String> expiredAttachproof(HttpServletRequest request) throws ViewException {

        RestResponse<String> restResponse = new RestResponse<>();

        restResponse.setResultCode(HttpStatus.OK.toString());
        restResponse.setResultMessage("사진 등록 유효기간이 만료되었습니다.");
        restResponse.setData(AttachProofStatus.ATTACH_PROOF_EXPIRED.getMessage());

        return restResponse;
    }

    @RequestMapping(value = "/invalidAttachproof")
    public RestResponse<String> invalidAttachproof(HttpServletRequest request) throws ViewException {

        RestResponse<String> restResponse = new RestResponse<>();

        restResponse.setResultCode("500");
        restResponse.setResultMessage("상담 번호가 유효하지 않습니다.");
        restResponse.setData(AttachProofStatus.ATTACH_PROOF_INVALID.getMessage());

        return restResponse;
    }
    */
}
