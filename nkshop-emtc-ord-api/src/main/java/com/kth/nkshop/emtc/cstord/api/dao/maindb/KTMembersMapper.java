package com.kth.nkshop.emtc.cstord.api.dao.maindb;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.Map;

/**
 * KT멤버스 로그 관리 Mapper
 *
 * @author jungmo
 * @since 25. 5. 25.
 * @version 1.0
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일         수정자       수정내용
 * ----------     --------     -------------------
 * 25. 5. 25.        jungmo      최초 생성
 * </pre>
 */
@Mapper
@Repository
public interface KTMembersMapper {

    /**
     * KT멤버스 사용/사용 취소 시 요청전문을 저장한다.
     *
     * @param map
     * @return String
     */
    int insertKtMembersL(Map<String, String> map);

    /**
     * KT멤버스 사용/사용 취소 시 응답전문을 저장한다.
     *
     * @param map
     * @return String
     */
    int updateKtMembersL(Map<String, String> map);
}