package com.blisssierra.hrms.service;

import com.blisssierra.hrms.dto.FaceVerifyResponseDto;
import com.blisssierra.hrms.entity.Employee;
import com.blisssierra.hrms.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Optional;

@Service
public class AttendanceService {

    private static final Logger log = LoggerFactory.getLogger(AttendanceService.class);

    @Value("${python.face.api.url}")
    private String pythonApiUrl;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private AttendanceApiService attendanceApiService;

    public FaceVerifyResponseDto verifyFace(String empId, MultipartFile livePhoto, boolean isClockedIn) {
        log.info("verifyFace: empId={}, photo={}B, isClockedIn={}",
                empId,
                livePhoto != null ? livePhoto.getSize() : 0,
                isClockedIn);

        if (empId == null || empId.trim().isEmpty()) {
            return fail("Employee ID is required");
        }

        String normalizedEmpId = empId.trim().toUpperCase();

        Optional<Employee> optional = employeeRepository.findByEmpId(normalizedEmpId);
        if (optional.isEmpty()) {
            log.warn("Employee not found: empId={}", normalizedEmpId);
            return fail("Employee not found: " + normalizedEmpId);
        }

        Employee employee = optional.get();
        String faceImagePaths = employee.getFaceImagePaths();
        log.info("faceImagePaths from DB: {}", faceImagePaths);

        if (faceImagePaths == null || faceImagePaths.trim().isEmpty()) {
            log.warn("No registered face found for empId={}", normalizedEmpId);
            return fail("No registered face found for this employee. Please complete face registration first.");
        }

        if (livePhoto == null || livePhoto.isEmpty()) {
            return fail("No live photo provided. Please allow camera access and try again.");
        }

        FaceVerifyResponseDto result = forwardToPython(normalizedEmpId, faceImagePaths, livePhoto);
        if (result.isMatch()) {
            boolean attendanceRecorded = persistAttendance(normalizedEmpId, isClockedIn);
            result.setAction(isClockedIn ? "checkout" : "checkin");
            result.setAttendanceRecorded(attendanceRecorded);

            if (!attendanceRecorded) {
                result.setMatch(false);
                result.setMessage("Face verified, but attendance could not be saved. Please try again.");
            }
        }

        return result;
    }

    public FaceVerifyResponseDto verifyFace(String empId, MultipartFile livePhoto) {
        return verifyFace(empId, livePhoto, false);
    }

    private boolean persistAttendance(String empId, boolean isClockedIn) {
        try {
            if (isClockedIn) {
                var result = attendanceApiService.recordCheckOut(empId);
                if (result.isPresent()) {
                    log.info("Check-out persisted for empId={}", empId);
                    return true;
                } else {
                    log.warn("Check-out requested but no open session found for empId={}", empId);
                    return false;
                }
            } else {
                attendanceApiService.recordCheckIn(empId);
                log.info("Check-in persisted for empId={}", empId);
                return true;
            }
        } catch (RuntimeException ex) {
            log.error("Failed to persist attendance for empId={}: {}", empId, ex.getMessage(), ex);
            return false;
        }
    }

    private FaceVerifyResponseDto forwardToPython(String empId, String faceImagePaths, MultipartFile livePhoto) {
        String url = pythonApiUrl + "/api/face/verify";
        log.info("Forwarding face verification to {}", url);

        try {
            RestTemplate restTemplate = new RestTemplate();

            byte[] photoBytes = livePhoto.getBytes();
            String filename = (livePhoto.getOriginalFilename() != null && !livePhoto.getOriginalFilename().isEmpty())
                    ? livePhoto.getOriginalFilename()
                    : "live.jpg";

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("empId", empId);
            body.add("faceImagePaths", faceImagePaths);

            ByteArrayResource photoResource = new ByteArrayResource(photoBytes) {
                @Override
                public String getFilename() {
                    return filename;
                }
            };

            HttpHeaders photoHeaders = new HttpHeaders();
            photoHeaders.setContentType(MediaType.IMAGE_JPEG);
            HttpEntity<ByteArrayResource> photoPart = new HttpEntity<>(photoResource, photoHeaders);
            body.add("photo", photoPart);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);

            ResponseEntity<FaceVerifyResponseDto> response =
                    restTemplate.postForEntity(url, request, FaceVerifyResponseDto.class);

            FaceVerifyResponseDto res = response.getBody();
            if (response.getStatusCode().is2xxSuccessful() && res != null) {
                log.info("Python response: match={}, score={}, msg={}",
                        res.isMatch(), res.getScore(), res.getMessage());
                return res;
            }

            log.error("Python returned non-2xx status: {}", response.getStatusCode());
            return fail("Face verification service returned an error. Please try again.");
        } catch (IOException | RestClientException e) {
            log.error("Error calling Python FastAPI: {}", e.getMessage(), e);
            return fail(
                    "Could not reach face verification service. Make sure the Python server is running on "
                            + pythonApiUrl + ". Error: " + e.getMessage()
            );
        }
    }

    private FaceVerifyResponseDto fail(String message) {
        return new FaceVerifyResponseDto(false, 0.0, message);
    }
}
