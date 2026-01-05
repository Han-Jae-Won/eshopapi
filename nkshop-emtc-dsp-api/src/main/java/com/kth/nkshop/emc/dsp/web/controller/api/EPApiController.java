/**
 * [KShopping] version [1.0.0]
 *
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 *
 * This is a proprietary software of kth corp, and you may not use this file except in compliance
 * with license agreement with kth corp. Any redistribution or use of this software, with or without
 * modification shall be strictly prohibited without prior written approval of kth corp, and the
 * copyright notice above does not evidence any actual or intended publication of such software.
 *
 */

package com.kth.nkshop.emc.dsp.web.controller.api;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.charset.Charset;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import javax.validation.Valid;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * [class 설명]
 *
 * @author pecman
 * @since 2019. 2. 26.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 2. 26.    pecman        최초작성
 *      </pre>
 */
@RestController("DspEPApiController")
@RequestMapping(value = "/api/ep")
@Api(value = "/api/ep", description = "EP")
public class EPApiController extends DefaultAPIController {

    private static final Logger LOG = LoggerFactory.getLogger(EPApiController.class);

    @Value("${ep.file.path}")
    private String serverPath;
    
    @ApiOperation(value = "EP 다운로드", notes = "EP파일을 다운로드합니다.", response = byte.class)
    @RequestMapping(value = "/{path}/{fileName:.+}", method = RequestMethod.GET, produces = MediaType.TEXT_PLAIN_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "다운로드", response = byte.class)
    })
    @ResponseBody
    public ResponseEntity<Resource> downloadEP(@Valid @PathVariable("path") String path,
            @PathVariable("fileName") String fileName) throws RestException {

        StringBuilder sb = new StringBuilder();
        sb.append(serverPath);
        sb.append("/").append(path).append("/");
        
        LOG.debug("fileurl:"+sb.toString());
        
        Path fileStorageLocation =
                Paths.get(sb.toString()).toAbsolutePath().normalize();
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

        //String contentType = "text/plain";
        ResponseEntity.ok().header("", "");
        
        
        String charset = "";
        //다나와, 에누리 (euc-kr)
        if("danawa".equals(path) || "enuri".equals(path)) {
            charset = "EUC-KR";
        }else {
            charset = "UTF-8";
        }
        
        /*
         * facebook content_type 변경  KSHOPSR-6522
         */
        if("facebook".contentEquals(path)) {
            return ResponseEntity.ok().contentType(new MediaType(MediaType.APPLICATION_XML, Charset.forName(charset)))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);
        }else {
            return ResponseEntity.ok().contentType(new MediaType(MediaType.TEXT_PLAIN, Charset.forName(charset)))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);
        }
    }
    
    @ApiOperation(value = "EPG 다운로드", notes = "EPG파일을 다운로드합니다.", response = byte.class)
    @RequestMapping(value = "/{path}/epg", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "다운로드", response = byte.class)
    })
    public ResponseEntity<JSONObject> downloadEPG(@Valid @PathVariable("path") String path,
            @RequestParam(value = "date", required = false) String date) throws RestException {

        StringBuilder sb = new StringBuilder();
        StringBuilder text = new StringBuilder();
        sb.append(serverPath);
        sb.append("/").append(path).append("/").append(date).append("_").append("epg").append(".txt");
        
        LOG.debug("fileurl:"+sb.toString());
        File file = null;
        FileReader filereader = null;
        JSONParser parser = null;
        Object obj = null;
        JSONObject jsonObj = null;
        List<JSONObject> items = null;
        String item_code = "";
        
        try{
            //파일 객체 생성
            file = new File(sb.toString());
            //입력 스트림 생성
            filereader = new FileReader(file);
            int singleCh = 0;
            while((singleCh = filereader.read()) != -1){
                text.append((char)singleCh);
            }
            
            parser = new JSONParser();
            obj = parser.parse(text.toString());
            jsonObj = (JSONObject) obj;
            //현재 편성시간 상품코드 세팅
            if(get_date(0).equals(date)) {
                if("smartdmb".equals(path)){

                    items = (List<JSONObject>)jsonObj.get("goods_list");
                    int get_time = Integer.valueOf(get_time());

                    if(null != items) {
                        for(JSONObject vo : items) {
                            int start_time = Integer.valueOf(vo.get("start_hm").toString());
                            int end_time = Integer.valueOf(vo.get("end_hm").toString());
                            if(start_time > end_time) {
                                end_time += 2400;
                            }
                            if(get_time >= start_time && get_time < end_time) {
                                item_code = vo.get("goods_code").toString();
                                break;
                            }
                        }
                    }
                    jsonObj.put("cur_goods_id", item_code);
                }else{


                    if("tvhub".equals(path)) {
                        items = (List<JSONObject>)jsonObj.get("items");
                    }else {
                        items = (List<JSONObject>)jsonObj.get("item");
                    }
                    int get_time = Integer.valueOf(get_time());

                    if(null != items) {
                        for(JSONObject vo : items) {
                            int start_time = Integer.valueOf(vo.get("start_time").toString());
                            int end_time = Integer.valueOf(vo.get("end_time").toString());
                            if(start_time > end_time) {
                                end_time += 2400;
                            }
                            if(get_time >= start_time && get_time < end_time) {
                                item_code = vo.get("item_code").toString();
                                break;
                            }
                        }
                    }
                    jsonObj.put("live_product", item_code);
                }
            }
        }catch (FileNotFoundException e) {
            throw new RestException(HttpStatus.NOT_FOUND, "not found");
        }catch(IOException e){
            LOG.warn(e.getMessage(), e);
        }catch(ParseException e) {
            LOG.warn(e.getMessage(), e);
        }finally {
            if(null != filereader) {
                try {
                    filereader.close();
                } catch (Exception e2) {
                    LOG.warn(e2.getMessage(), e2);
                }
            }
        }
        
        return new ResponseEntity<JSONObject>(jsonObj, HttpStatus.OK);
    }
    
    @ApiOperation(value = "EPG듀얼 다운로드", notes = "EPG듀얼 파일을 다운로드합니다.", response = byte.class)
    @RequestMapping(value = "/{path}/epg_dual", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "다운로드", response = byte.class)
    })
    public ResponseEntity<JSONObject> downloadEPGDUAL(@Valid @PathVariable("path") String path,
            @RequestParam(value = "date", required = false) String date) throws RestException {

        StringBuilder sb = new StringBuilder();
        StringBuilder text = new StringBuilder();
        sb.append(serverPath);
        sb.append("/").append(path).append("/").append(date).append("_").append("epg_dual").append(".txt");
        
        LOG.debug("fileurl:"+sb.toString());
        File file = null;
        FileReader filereader = null;
        JSONParser parser = null;
        Object obj = null;
        JSONObject jsonObj = null;
        List<JSONObject> items = null;
        String item_code = "";
        
        try{
            //파일 객체 생성
            file = new File(sb.toString());
            //입력 스트림 생성
            filereader = new FileReader(file);
            int singleCh = 0;
            while((singleCh = filereader.read()) != -1){
                text.append((char)singleCh);
            }
            
            parser = new JSONParser();
            obj = parser.parse(text.toString());
            jsonObj = (JSONObject) obj;
            //현재 편성시간 상품코드 세팅
            if(get_date(0).equals(date)) {
                if("hsmoa".equals(path) || "livehome".equals(path) || "tvhub".equals(path)) {
                    
                    if("tvhub".equals(path)) {
                        items = (List<JSONObject>)jsonObj.get("items");
                    }else {
                        items = (List<JSONObject>)jsonObj.get("item");
                    }
                    int get_time = Integer.valueOf(get_time());
                    
                    if(null != items) {
                        for(JSONObject vo : items) {
                            int start_time = Integer.valueOf(vo.get("start_time").toString());
                            int end_time = Integer.valueOf(vo.get("end_time").toString());
                            if(start_time > end_time) {
                                end_time += 2400;
                            }
                            if(get_time >= start_time && get_time < end_time) {
                                item_code = vo.get("item_code").toString();
                                break;
                            }
                        }
                    }
                    jsonObj.put("live_product", item_code);
                } else if("smartdmb".equals(path)) {
                    items = (List<JSONObject>)jsonObj.get("goods_list");
                    int get_time = Integer.valueOf(get_time());
                    
                    if(null != items) {
                        for(JSONObject vo : items) {
                            int start_time = Integer.valueOf(vo.get("start_hm").toString());
                            int end_time = Integer.valueOf(vo.get("end_hm").toString());
                            if(start_time > end_time) {
                                end_time += 2400;
                            }
                            if(get_time >= start_time && get_time < end_time) {
                                item_code = vo.get("goods_code").toString();
                                break;
                            }
                        }
                    }
                    jsonObj.put("cur_goods_id", item_code);
                }
            }
        }catch (FileNotFoundException e) {
            throw new RestException(HttpStatus.NOT_FOUND, "not found");
        }catch(IOException e){
            LOG.warn(e.getMessage(), e);
        }catch(ParseException e) {
            LOG.warn(e.getMessage(), e);
        }finally {
            if(null != filereader) {
                try {
                    filereader.close();
                } catch (Exception e2) {
                    LOG.warn(e2.getMessage(), e2);
                }
            }
        }
        
        return new ResponseEntity<JSONObject>(jsonObj, HttpStatus.OK);
    }
    
    
    public String get_date(int val) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date());
        cal.add(Calendar.DATE, val);

        SimpleDateFormat df = new SimpleDateFormat ( "yyyyMMdd", Locale.KOREA );
        return df.format(cal.getTime());
    }
    
    public String get_time() {
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date());

        SimpleDateFormat df = new SimpleDateFormat ( "HHmm", Locale.KOREA );
        return df.format(cal.getTime());
    }
}
