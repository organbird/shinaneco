package com.smhrd.shinaneco.service;

import com.smhrd.shinaneco.entity.Client;
import com.smhrd.shinaneco.entity.Person;
import com.smhrd.shinaneco.entity.Schedule;
import com.smhrd.shinaneco.repository.ClientRepository;
import com.smhrd.shinaneco.repository.PersonRepository;
import com.smhrd.shinaneco.repository.ScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExcelExportService {

    private final ScheduleRepository scheduleRepository;
    private final PersonRepository personRepository;
    private final ClientRepository clientRepository;

    /**
     * 스케줄 목록 Excel 내보내기
     */
    public byte[] exportSchedules(LocalDate startDate, LocalDate endDate) throws IOException {
        List<Schedule> schedules = scheduleRepository.findByScheduleDateBetweenOrderByScheduleDateAscStartTimeAsc(startDate, endDate);

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("스케줄");

            // 헤더 스타일
            CellStyle headerStyle = createHeaderStyle(workbook);

            // 헤더 행
            Row headerRow = sheet.createRow(0);
            String[] headers = {"날짜", "고객명", "작업장소", "시작시간", "종료시간", "작업유형", "투입인력", "남자단가", "여자단가", "총비용", "입금상태", "비고"};

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // 데이터 행
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            int rowNum = 1;
            for (Schedule schedule : schedules) {
                Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue(schedule.getScheduleDate().format(dateFormatter));
                row.createCell(1).setCellValue(schedule.getClient() != null ? schedule.getClient().getClientName() : "");
                row.createCell(2).setCellValue(schedule.getWorkAddress() != null ? schedule.getWorkAddress() : "");
                row.createCell(3).setCellValue(schedule.getStartTime() != null ? schedule.getStartTime() : "");
                row.createCell(4).setCellValue(schedule.getEndTime() != null ? schedule.getEndTime() : "");
                row.createCell(5).setCellValue(schedule.getWorkType() != null ? schedule.getWorkType() : "");

                // 투입 인력
                String workers = schedule.getWorkers() != null ?
                        schedule.getWorkers().stream()
                                .map(Person::getKoreanNickname)
                                .collect(Collectors.joining(", ")) : "";
                row.createCell(6).setCellValue(workers);

                row.createCell(7).setCellValue(schedule.getPriceMale() != null ? schedule.getPriceMale() : 0);
                row.createCell(8).setCellValue(schedule.getPriceFemale() != null ? schedule.getPriceFemale() : 0);
                row.createCell(9).setCellValue(schedule.getTotalCost() != null ? schedule.getTotalCost() : 0);
                row.createCell(10).setCellValue("paid".equals(schedule.getPaymentStatus()) ? "입금완료" : "미입금");
                row.createCell(11).setCellValue(schedule.getNote() != null ? schedule.getNote() : "");
            }

            // 열 너비 자동 조정
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    /**
     * 인력(출근부) 목록 Excel 내보내기
     */
    public byte[] exportAttendance(LocalDate startDate, LocalDate endDate) throws IOException {
        List<Person> persons = personRepository.findAll();
        List<Schedule> schedules = scheduleRepository.findByScheduleDateBetweenOrderByScheduleDateAscStartTimeAsc(startDate, endDate);

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("출근부");

            // 헤더 스타일
            CellStyle headerStyle = createHeaderStyle(workbook);

            // 헤더 행
            Row headerRow = sheet.createRow(0);
            String[] headers = {"인력명", "영문명", "국적", "성별", "연락처", "출근일수", "총근무시간(추정)"};

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // 데이터 행
            int rowNum = 1;
            for (Person person : persons) {
                Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue(person.getKoreanNickname() != null ? person.getKoreanNickname() : "");
                row.createCell(1).setCellValue(person.getEnglishName() != null ? person.getEnglishName() : "");
                row.createCell(2).setCellValue(person.getCountry() != null ? person.getCountry().getName() : "");
                row.createCell(3).setCellValue("male".equals(person.getGender()) ? "남" : "여");
                row.createCell(4).setCellValue(person.getPhoneNumber() != null ? person.getPhoneNumber() : "");

                // 해당 기간 출근 일수 계산
                long workDays = schedules.stream()
                        .filter(s -> s.getWorkers() != null && s.getWorkers().contains(person))
                        .count();
                row.createCell(5).setCellValue(workDays);

                // 총 근무 시간 추정 (스케줄 시간 기준)
                int totalHours = schedules.stream()
                        .filter(s -> s.getWorkers() != null && s.getWorkers().contains(person))
                        .mapToInt(s -> calculateWorkHours(s.getStartTime(), s.getEndTime()))
                        .sum();
                row.createCell(6).setCellValue(totalHours + "시간");
            }

            // 열 너비 자동 조정
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    /**
     * 고객 목록 Excel 내보내기
     */
    public byte[] exportClients() throws IOException {
        List<Client> clients = clientRepository.findAll();

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("고객목록");

            // 헤더 스타일
            CellStyle headerStyle = createHeaderStyle(workbook);

            // 헤더 행
            Row headerRow = sheet.createRow(0);
            String[] headers = {"고객명", "연락처", "상세정보", "작업주소"};

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // 데이터 행
            int rowNum = 1;
            for (Client client : clients) {
                Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue(client.getClientName() != null ? client.getClientName() : "");
                row.createCell(1).setCellValue(client.getPhoneNumber() != null ? client.getPhoneNumber() : "");
                row.createCell(2).setCellValue(client.getDetails() != null ? client.getDetails() : "");

                // 작업 주소들
                String addresses = client.getWorkAddresses() != null ?
                        client.getWorkAddresses().stream()
                                .map(wa -> wa.getAddress())
                                .collect(Collectors.joining(" / ")) : "";
                row.createCell(3).setCellValue(addresses);
            }

            // 열 너비 자동 조정
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    /**
     * 인력 목록 Excel 내보내기
     */
    public byte[] exportPersons() throws IOException {
        List<Person> persons = personRepository.findAll();

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("인력목록");

            // 헤더 스타일
            CellStyle headerStyle = createHeaderStyle(workbook);

            // 헤더 행
            Row headerRow = sheet.createRow(0);
            String[] headers = {"한글이름", "영문이름", "국적", "성별", "생년월일", "연락처", "은행", "계좌번호", "비고"};

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // 데이터 행
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            int rowNum = 1;
            for (Person person : persons) {
                Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue(person.getKoreanNickname() != null ? person.getKoreanNickname() : "");
                row.createCell(1).setCellValue(person.getEnglishName() != null ? person.getEnglishName() : "");
                row.createCell(2).setCellValue(person.getCountry() != null ? person.getCountry().getName() : "");
                row.createCell(3).setCellValue("male".equals(person.getGender()) ? "남" : "여");
                row.createCell(4).setCellValue(person.getDateOfBirth() != null ? person.getDateOfBirth().format(dateFormatter) : "");
                row.createCell(5).setCellValue(person.getPhoneNumber() != null ? person.getPhoneNumber() : "");
                row.createCell(6).setCellValue(person.getBankName() != null ? person.getBankName() : "");
                row.createCell(7).setCellValue(person.getBanking() != null ? person.getBanking() : "");
                row.createCell(8).setCellValue(person.getNote() != null ? person.getNote() : "");
            }

            // 열 너비 자동 조정
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);

        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);

        return style;
    }

    private int calculateWorkHours(String startTime, String endTime) {
        if (startTime == null || endTime == null) return 0;
        try {
            String[] startParts = startTime.split(":");
            String[] endParts = endTime.split(":");
            int startHour = Integer.parseInt(startParts[0]);
            int endHour = Integer.parseInt(endParts[0]);
            return Math.max(0, endHour - startHour);
        } catch (Exception e) {
            return 0;
        }
    }
}
