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

package com.kth.nkshop.emc.cstord.web.service.impl;

import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;

import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.SecureRandom;
import java.text.DecimalFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Set;
import java.util.regex.Pattern;

import javax.imageio.ImageIO;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.drew.imaging.ImageMetadataReader;
import com.drew.imaging.ImageProcessingException;
import com.drew.metadata.Directory;
import com.drew.metadata.Metadata;
import com.drew.metadata.MetadataException;
import com.drew.metadata.exif.ExifIFD0Directory;
import com.drew.metadata.jpeg.JpegDirectory;
import com.kth.nkshop.emc.common.exception.FileStorageException;
import com.kth.nkshop.emc.common.tvapp.util.DateUtil;
import com.kth.nkshop.emc.common.util.CommonUtil;

import com.kth.nkshop.emc.cstord.web.service.FileStorageService;
import com.kth.nkshop.emtc.domain.common.FileStorageEntity;

/**
 * [class 설명] 
 *
 * @author sehun
 * @since 2019. 4. 25.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 4. 25.    sehun        최초작성
 *      </pre>
 */
@Service("OrdFileStorageServiceImpl")
public class FileStorageServiceImpl implements FileStorageService {
    
    //private final Path fileStorageLocation;
    
    private static final Logger LOG = LoggerFactory.getLogger(FileStorageServiceImpl.class);
    
    /* 허용된 업로드파일 확장자 */
    @Value("${uploadfile.allowed.ext}")
    private String allowedExtension;
    
    @Value("${file.upload-dir}")
    private String uploadDir;
    
    private Set<PosixFilePermission> permission = PosixFilePermissions.fromString("rwxr-xr-x");
    
    private String activeProfile = CommonUtil.nvl(System.getProperty("spring.profiles.active"));
    
    /*
    @Autowired
    public FileStorageServiceImpl(FileUploadConfig fileUploadConfig) {
        LOG.info("called FileStorageServiceImpl:"+fileUploadConfig.getUploadDir());
        uploadDir = fileUploadConfig.getUploadDir();
        
        StringBuilder uploadDirStringBuilder = new StringBuilder();
        uploadDirStringBuilder.append(fileUploadConfig.getUploadDir());
        uploadDirStringBuilder.append(calcSubPath());
        
        String uploadDir = uploadDirStringBuilder.toString();
        LOG.info("url:"+uploadDir);
        Path path = Paths.get(uploadDir);
        
        this.fileStorageLocation = getFileStorageLocation();
        
        try {
            if(!activeProfile.equalsIgnoreCase("local")) {
                /*
                this.permission = Files.readAttributes(path,PosixFileAttributes.class).permissions();
                
                this.permission.add(PosixFilePermission.OWNER_READ);
                this.permission.add(PosixFilePermission.OWNER_WRITE);
                this.permission.add(PosixFilePermission.OWNER_EXECUTE);
                
                this.permission.add(PosixFilePermission.GROUP_READ);
                this.permission.add(PosixFilePermission.GROUP_EXECUTE);
                
                this.permission.add(PosixFilePermission.OTHERS_READ);
                this.permission.add(PosixFilePermission.OTHERS_EXECUTE);
                */
        		/*
                FileAttribute<Set<PosixFilePermission>> fileAttribute = PosixFilePermissions.asFileAttribute(this.permission);        
                
                Files.createDirectories(this.fileStorageLocation, fileAttribute);
                // 생성한 다음에 퍼미션 주면 됩니다. 
                Files.setPosixFilePermissions(this.fileStorageLocation, this.permission);
                LOG.info("dir created and permission seted.");
            }else {
                Files.createDirectories(this.fileStorageLocation);
            }
        } catch(Exception ex) {
            throw new FileStorageException("Could not create the directory where the uploaded files will be stored" + ex);
        }
    }
    */
    
    /** 
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see com.kth.nkshop.emtc.dsp.api.service.FileStorageService#storeFile(org.springframework.web.multipart.MultipartFile)
    */
    @Override
    public FileStorageEntity storeFile(MultipartFile file) {
    	Path fileStorageLocation = getFileStorageLocation();
    	
        FileStorageEntity entity = new FileStorageEntity();
        String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());
        String[] divideFileName = StringUtils.cleanPath(file.getOriginalFilename()).split(Pattern.quote("."));
        
        String fileName = String.valueOf(new SecureRandom().nextInt(1000000000)+1000000000);
        String fileExtension = divideFileName[divideFileName.length -1];
        
        try {
            if(originalFileName.contains("..")) {
                throw new FileStorageException("Filename contains invalid path sequence " + fileName);
            }
            
            if(allowedExtension.indexOf(fileExtension.toLowerCase()) < 0) {
                throw new FileStorageException("File extension contains invalid " + fileExtension);
            }
            
            Path targetLocation = fileStorageLocation.resolve(fileName+"."+fileExtension);
            Files.copy(this.makeRotateImage( file, fileExtension), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            if(!activeProfile.equalsIgnoreCase("local")) {
                Files.setPosixFilePermissions(targetLocation, this.permission);
            }
            
            entity.setFileName(fileName);
            entity.setFileExtension(fileExtension);
            
            Date now = new Date();
            String year = DateUtil.getFormattedDate(now, "yyyy");
            String month = DateUtil.getFormattedDate(now, "MM");
            String day = DateUtil.getFormattedDate(now, "dd");
            entity.setUploadUrlAddress(year+"/"+month+"/"+day);
            //entity.setUploadUrlAddress(this.fileStorageLocation.toString());
            return entity;
    	} catch (ImageProcessingException ipe) {
    		throw new FileStorageException("Could not store file " + fileName + " Please try again!", ipe);
    	} catch (MetadataException me) {
    		throw new FileStorageException("Could not store file " + fileName + " Please try again!", me);
        } catch(IOException ex) {
            throw new FileStorageException("Could not store file " + fileName + " Please try again!", ex);
        }
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.FileStorageService#deleteFile(java.lang.String)
     */
    @Override
    public void deleteFile(String targetFilePath) {
        try {
            Files.delete(Paths.get(targetFilePath));
        } catch (IOException ex) {
//            throw new FileStorageException("Could not delete file", ex);
        	LOG.debug("Could not delete file : "+targetFilePath); 
        }
    }
    
    private String calcSubPath() {
        
        Calendar cal = Calendar.getInstance();
        
        String yearPath = File.separator + cal.get(Calendar.YEAR);
        checkCreatedDir(yearPath);
        String monthPath = yearPath + File.separator + new DecimalFormat("00").format(cal.get(Calendar.MONTH)+1);
        checkCreatedDir(monthPath);
        String datePath = monthPath + File.separator + new DecimalFormat("00").format(cal.get(Calendar.DATE));
        checkCreatedDir(datePath);
        return datePath;
    }
    
    private void checkCreatedDir(String dir) {
    	FileAttribute<Set<PosixFilePermission>> fileAttribute = PosixFilePermissions.asFileAttribute(this.permission);  
    	
    	StringBuilder uploadDirStringBuilder = new StringBuilder();
        uploadDirStringBuilder.append(this.uploadDir);
        uploadDirStringBuilder.append(dir);
        
        String wholeUploadDir = uploadDirStringBuilder.toString();
        Path fileStorageLocation = Paths.get(wholeUploadDir).toAbsolutePath().normalize();
        
        if(!Files.exists(fileStorageLocation, new LinkOption[] {LinkOption.NOFOLLOW_LINKS})) {
	        try {
	        	Files.createDirectories(fileStorageLocation, fileAttribute);
	        	Files.setPosixFilePermissions(fileStorageLocation, this.permission);    
	        }catch(Exception e) {
	        	LOG.error("디렉토리 생성중 오류발생", e);
	        }
        }
    }
    
    private Path getFileStorageLocation() {
    	Path fileStorageLocation;
    	
    	LOG.info("called FileStorageServiceImpl:"+ this.uploadDir);
        StringBuilder uploadDirStringBuilder = new StringBuilder();
        uploadDirStringBuilder.append(this.uploadDir);
        uploadDirStringBuilder.append(calcSubPath());
        
        String wholeUploadDir = uploadDirStringBuilder.toString();
        LOG.info("url:"+wholeUploadDir);
        Path path = Paths.get(wholeUploadDir);
        
        fileStorageLocation = path.toAbsolutePath().normalize();
        
        return fileStorageLocation;
    }
    
    /**
     * 세로로 찍은 사진이미지 가로로 보이는 문제를 metadata Orientation 변경으로 수정.
     * @param file
     * @param fileExtension
     * @return
     * @throws IOException
     * @throws ImageProcessingException
     * @throws MetadataException
     */
    private InputStream makeRotateImage( MultipartFile file, String fileExtension) throws IOException, ImageProcessingException, MetadataException {

    	InputStream retIs = null;
		try {
			
			BufferedImage image = null;
			
			int tempWidth = 0; // 이미지 가로, 세로 교차를 위한 임의 변수 
			int width = 0;
			int height = 0;
			
			int orientation = 1; // 회전정보, 1. 0도, 3. 180도, 6. 270도, 8. 90도 회전한 정보
			
			LOG.info("makeRotateImage ================================ : " + file.getName());
			
			// 2. 원본 파일의 Orientation 정보를 읽는다. 
			Metadata metadata = null; // 이미지 메타 데이터 객체
			Directory directory = null; // 이미지의 Exif 데이터를 읽기 위한 객체 			
			JpegDirectory jpegDirectory = null; // JPG 이미지 정보를 읽기 위한 객체
			
			metadata = ImageMetadataReader.readMetadata(file.getInputStream());
			if( metadata == null) {
				LOG.info("metadata(이미지 메타 데이터 객체) is null");
				return file.getInputStream();	
			}
			
			directory = metadata.getFirstDirectoryOfType(ExifIFD0Directory.class);
			if(directory == null){
				LOG.info("directory(이미지의 Exif 데이터를 읽기 위한 객체 ) is null");
				return file.getInputStream();
			}
			
			orientation = directory.getInt(ExifIFD0Directory.TAG_ORIENTATION); // 회전정보
			LOG.info("orientation(회전정보) 2~8 값은 이미지 돌리기 : " + orientation);
			if( orientation <= 0 || orientation < 1 && orientation > 8) {
				return file.getInputStream();
			}
			
			jpegDirectory = metadata.getFirstDirectoryOfType(JpegDirectory.class);
			if(jpegDirectory == null){
				LOG.info("directory(JPG 이미지 정보를 읽기 위한 객체) is null");
				return file.getInputStream();
			}
			
			width = jpegDirectory.getImageWidth(); // 가로
			height = jpegDirectory.getImageHeight(); // 세로
			if( width <= 0 || height <= 0) {
				return file.getInputStream();
			}
			LOG.info("width : " + width);
			LOG.info("height : " + height);
			
			// 3. 변경할 값들을 설정한다. 
			AffineTransform atf = new AffineTransform(); 
			switch (orientation) {
				case 1: break; 
				case 2: // Flip X 
				atf.scale(-1.0, 1.0); 
				atf.translate(-width, 0); 
				break; 
				case 3: // PI rotation 
				atf.translate(width, height); 
				atf.rotate(Math.PI); break; 
				case 4: // Flip Y 
				atf.scale(1.0, -1.0); 
				atf.translate(0, -height); 
				break; 
				case 5: // - PI/2 and Flip X 
				atf.rotate(-Math.PI / 2); 
				atf.scale(-1.0, 1.0); 
				break; 
				case 6: // -PI/2 and -width 
				atf.translate(height, 0); 
				atf.rotate(Math.PI / 2); 
				break; 
				case 7: // PI/2 and Flip 
				atf.scale(-1.0, 1.0); 
				atf.translate(-height, 0); 
				atf.translate(0, width); 
				atf.rotate( 3 * Math.PI / 2); 
				break; 
				case 8: // PI / 2 
				atf.translate(0, width); 
				atf.rotate( 3 * Math.PI / 2); 
				break; 
			}
			
			switch (orientation) {
				case 5: 
				case 6: 
				case 7: 
				case 8: 
				tempWidth = width; 
				width = height; 
				height = tempWidth; 
				break; 
			}
		
			image = ImageIO.read(file.getInputStream());
            if (image == null) {
                return file.getInputStream();
            }

			BufferedImage afterImage = new BufferedImage(width, height, image.getType()); 
			AffineTransformOp rotateOp = new AffineTransformOp(atf, AffineTransformOp.TYPE_BILINEAR); 
			BufferedImage rotatedImage = rotateOp.filter(image, afterImage);
			
	        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
	        ImageIO.write( rotatedImage, fileExtension, byteArrayOutputStream);
	        retIs = new ByteArrayInputStream(byteArrayOutputStream.toByteArray());
    	} catch (ImageProcessingException ipe) {
    		LOG.debug("ImageProcessingException : ", ipe);
    		retIs = file.getInputStream();
    	} catch (MetadataException me) {
    		LOG.debug("MetadataException : ", me);
    		retIs = file.getInputStream();
		} catch (IOException e) {
			LOG.debug("Image 회전정보 수정중 오류발생 IOException : ", e);
			retIs = file.getInputStream();
		}

		return retIs;
    }
}
