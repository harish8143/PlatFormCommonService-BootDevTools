package com.epsoft.ezflow.program.service.impl;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.nio.file.Files;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.servlet.http.HttpServletRequest;

import lombok.extern.log4j.Log4j2;
import org.apache.poi.hssf.usermodel.HSSFPalette;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.util.Units;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.model.XWPFHeaderFooterPolicy;
import org.apache.poi.xwpf.usermodel.Document;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFHeader;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFPictureData;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell.XWPFVertAlign;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.apache.xmlbeans.XmlCursor;
import org.json.JSONArray;
import org.json.JSONObject;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTP;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTR;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTSectPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTText;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.Base64Utils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import com.epsoft.ezflow.program.model.Initiatives;
import com.epsoft.ezflow.program.model.ProcessDesignDocument;
import com.epsoft.ezflow.program.model.ProcessDesignDocumentTempalate;
import com.epsoft.ezflow.program.model.ProcessQuestionnaire;
import com.epsoft.ezflow.program.model.ProcessUnderstanding;
import com.aiotal.clientlib.authentication.util.Utils;
import com.epsoft.ezflow.program.config.TimezoneConverter;
import com.epsoft.ezflow.program.exception.Constants;
import com.epsoft.ezflow.program.exception.ProgramErrorCodes;
import com.epsoft.ezflow.program.model.FilesMetaData;
import com.epsoft.ezflow.program.model.Programs;
import com.epsoft.ezflow.program.model.Projects;
import com.epsoft.ezflow.program.model.Resources;
import com.epsoft.ezflow.program.model.RpaDesign;
import com.epsoft.ezflow.program.model.Tasks;
import com.epsoft.ezflow.program.repository.FilesMetaDataRepository;
import com.epsoft.ezflow.program.repository.InitiativesRepo;
import com.epsoft.ezflow.program.repository.ProcessQuestionnaireRepo;
import com.epsoft.ezflow.program.repository.ProcessUnderstandingRepo;
import com.epsoft.ezflow.program.repository.ProgramsRepository;
import com.epsoft.ezflow.program.repository.ProjectsRepository;
import com.epsoft.ezflow.program.repository.RpaDesignRepo;
import com.epsoft.ezflow.program.service.ProgramService;
import com.zaxxer.hikari.HikariDataSource;

@Service
@Log4j2
@CacheConfig(cacheNames = "programCache")
@Configuration
@RefreshScope
public class ProgramServiceImpl implements ProgramService{
	
	@Autowired
	ProgramsRepository programsRepository;

	@Autowired
	ProjectsRepository projectsRepository;
	
	@Autowired
	ProcessUnderstandingRepo processUnderstandingRepo;
	
	@Autowired
	RpaDesignRepo rpaDesignRepo;
	
	@Autowired
	InitiativesRepo initiativesRepo;
	
	@Autowired
	ProcessQuestionnaireRepo processQuestionnaireRepo;
	
	@Autowired
    FilesMetaDataRepository filesMetaDataRepository;
	
	@Autowired
	HttpServletRequest request;
	
	@PersistenceContext(unitName = "entityManagerFactory")
	EntityManager entityManager;
	
	@Value("${environment}")
	String environment;

	@Value("${envusername}")
	String envusername;

	@Value("${envpassword}")
	String envpassword;

	@Value("${envdb}")
	String envdb;
	
	@Value("${authorization.service.role.url}")
	private String roleURL;
	
	
	//@Caching(put= {@CachePut(value = "program", key = "#program.id") },
	         //evict= {@CacheEvict(cacheNames = "projects", allEntries = true)})
	@Override
	public Map<String, Object> saveProgram(Programs program) {
		Map<String, Object> response = new HashMap<>();
		 String userName = Utils.getUserName();
		try {
		Programs programs = programsRepository.findbyProgram(program.getProgramName());
		if(programs != null) {
			response.put("errorCode", ProgramErrorCodes.PROGRAM_EXISTED.getErrorCode());
			response.put("errorMessage", ProgramErrorCodes.PROGRAM_EXISTED.getErrorMsg());
			return response;
		}
		program.setCreatedBy(userName);
		program.setDescription(program.getDescription());
		program.setLastModifiedBy(userName);
		program.setCreatedTimestamp(getCurrentTime());
		program.setLastModifiedTimestamp(getCurrentTime());
		Programs programid = programsRepository.save(program);
		response.put(Constants.MESSAGE, Constants.PROGRAM_CREATED);
		response.put("program", programid);
		}catch(Exception e) {
			e.printStackTrace();
			log.error("There is an error while creating program " +e.getMessage() );
			response.put("errorCode", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorCode());
			response.put("errorMessage", ProgramErrorCodes.INTERNAL_SERVER_ERROR.getErrorMsg());
			return response;
		}
		return response;
	}

//	@Cacheable(cacheNames = "programs")
	@Override
	public List<Programs> fetchAll(String timezone) {
		List<Programs> programs = programsRepository.findAll();
		programs.forEach(p -> {		
		p.setType("Program");
		try {
			p.setLastModifiedTimestamp(TimezoneConverter.getLocalDateTime(p.getLastModifiedTimestamp(), timezone));
			p.setCreatedTimestamp(TimezoneConverter.getLocalDateTime(p.getCreatedTimestamp(), timezone));
		} catch (Exception e) {
			//e.printStackTrace();
			log.error("Error occured while converting timestamp "+ e.getMessage());
		}
	});
		return programs;
	}

	public static LocalDateTime getCurrentTime() {
		 return LocalDateTime.now(ZoneId.of("UTC"));
	}

	/**
	 * this method for export project details information
	 * @param projectId, timezone
	 * @author harish.reddi
	 * 
	 */
	@Override
	public Map<String, Object> exportProject(Long projectId, String timezone) throws IOException {
		Map<String, Object> response = new HashMap<>();
		JdbcTemplate jdbcTemplate = new JdbcTemplate();
		jdbcTemplate.setDataSource(getDatasoureConfig());
		Projects project = projectsRepository.findProjectById(projectId);
		int resourcesCount = project.getResource().size();
		  String processName = "Optional Field";
		String process = null;
		Integer version = null;
		if (project.getProcess() != null && !project.getProcess().isEmpty()) {
			String query = "select process.bpmn_process_name,process.version from bpmn_process_info process where id = "
					+ project.getProcess();
			Query q = entityManager.createNativeQuery(query);
			List<Object[]> list = q.getResultList();
			if (!(list.isEmpty())) {
				for (Object[] obj : list) {
					process = (String) obj[0];
					version = (Integer) obj[1];
				}
				if (version == 0) {
					version = 1;
				}
				processName = process + " (V" + version + ".0)";
			}
		}
        //String query = "select process_info_id from vcm_process_grp_info where process_info_name = '" +project.getProcess()+"'";
		//Query q = entityManager.createNativeQuery(query);
		// Object processIdObj = q.getResultList().get(0);
		//String processId = processIdObj.toString();
		String emailOwner = project.getOwner();
		String processOwner = project.getProcessOwner();
		
		String queryownerFirstName = "SELECT first_name\r\n"
				+ "FROM public.users\r\n"
				+ "where user_id = "+"'"+emailOwner+"'";
		String ownerfirstName = jdbcTemplate.queryForObject(queryownerFirstName, String.class);
		
		String queryOwnerLastName = "SELECT last_name\r\n"
				+ "FROM public.users\r\n"
				+ "where user_id = "+"'"+emailOwner+"'";
		String ownerlastName = jdbcTemplate.queryForObject(queryOwnerLastName, String.class);
		String ownerfinalName = ownerfirstName+" "+ownerlastName;
		String queryprocessownerFirstName = "SELECT first_name\r\n"
				+ "FROM public.users\r\n"
				+ "where user_id = "+"'"+processOwner+"'";
		String processownerfirstName = jdbcTemplate.queryForObject(queryprocessownerFirstName, String.class);
		
		String queryprocessOwnerLastName = "SELECT last_name\r\n"
				+ "FROM public.users\r\n"
				+ "where user_id = "+"'"+processOwner+"'";
		String processownerlastName = jdbcTemplate.queryForObject(queryprocessOwnerLastName, String.class);
		String processownerfinalName = processownerfirstName+" "+processownerlastName;
		log.debug("creating workbook");
		XSSFWorkbook workbook = new XSSFWorkbook();
		XSSFSheet spreadsheet = workbook.createSheet(" Project Details ");
		CellStyle headStyle;
		CellStyle style1;//for Main Header
		CellStyle style2;//for Column Header
		CellStyle borderStyle;
		CellStyle columnHeaderStyle;
		XSSFFont headFont,font1,font2;
				
		headFont = workbook.createFont();
		headFont.setBold(true);
		headFont.setColor(HSSFColor.HSSFColorPredefined.WHITE.getIndex());
		headFont.setFontHeightInPoints((short)12);
		
        font1 = workbook.createFont();
        font1.setBold(true);
        font1.setFontHeightInPoints((short)12);
        
        font2 = workbook.createFont();
        font2.setFontHeightInPoints((short)12);
        
        headStyle = workbook.createCellStyle();
        headStyle.setWrapText(true);
        HSSFWorkbook hwb = new HSSFWorkbook();
        HSSFPalette palette = hwb.getCustomPalette();
        HSSFColor myColor = palette.findSimilarColor(0, 28, 71);
        short palIndex = myColor.getIndex();
        headStyle.setFillForegroundColor(palIndex);
        headStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headStyle.setFont(headFont);
        headStyle.setAlignment(HorizontalAlignment.CENTER);
        columnHeaderStyle = workbook.createCellStyle();
        HSSFWorkbook swb = new HSSFWorkbook();
        HSSFPalette secPallate = swb.getCustomPalette();
        HSSFColor secColor = secPallate.findSimilarColor(221,221,221);
        short secIndex = secColor.getIndex();
        columnHeaderStyle.setFillForegroundColor(secIndex);
        columnHeaderStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        columnHeaderStyle.setFont(font1);
        columnHeaderStyle.setAlignment(HorizontalAlignment.CENTER);
        columnHeaderStyle.setBorderTop(BorderStyle.MEDIUM);
        columnHeaderStyle.setBorderRight(BorderStyle.MEDIUM);
        columnHeaderStyle.setBorderBottom(BorderStyle.MEDIUM);
        columnHeaderStyle.setBorderLeft(BorderStyle.MEDIUM);
        
        style1 = workbook.createCellStyle();
        style1.setFont(font1);
        style1.setBorderTop(BorderStyle.MEDIUM);
        style1.setBorderRight(BorderStyle.MEDIUM);
        style1.setBorderBottom(BorderStyle.MEDIUM);
        style1.setBorderLeft(BorderStyle.MEDIUM);
        
        style2 = workbook.createCellStyle();
        style2.setFont(font2);
        style2.setBorderTop(BorderStyle.MEDIUM);
        style2.setBorderRight(BorderStyle.MEDIUM);
        style2.setBorderBottom(BorderStyle.MEDIUM);
        style2.setBorderLeft(BorderStyle.MEDIUM);
        
        borderStyle = workbook.createCellStyle();
        borderStyle.setBorderTop(BorderStyle.MEDIUM);
        borderStyle.setBorderRight(BorderStyle.MEDIUM);
        borderStyle.setBorderBottom(BorderStyle.MEDIUM);
        borderStyle.setBorderLeft(BorderStyle.MEDIUM);
        
       SimpleDateFormat sd =  new SimpleDateFormat("MMM dd,yyyy");
        //project details
       log.debug("creating projectdetails sheet");
		XSSFRow row;
		row = spreadsheet.createRow(0);
		Cell cell = row.createCell(0);
        cell.setCellValue("Project Details");
        cell.setCellStyle(headStyle);
        spreadsheet.addMergedRegion(new CellRangeAddress(0,0,0,1));
        Optional<Initiatives> inList = initiativesRepo.findById(Long.parseLong(project.getInitiatives()));
        String startDate =sd.format(project.getStartDate());
        String endDate = sd.format(project.getEndDate());
        String data = "Name-S1:"
        		+(project.getProjectName() != null && !project.getProjectName().equals("") ? project.getProjectName() : "NA") +"-S2:"
        		+ "Description-S1:"
        		+ (project.getProjectPurpose() != null && !project.getProjectPurpose().equals("") ? project.getProjectPurpose() : "NA")+"-S2:"
        		+ "Department-S1:"
        		+ project.getMapValueChain()+"-S2:"
        		+ "Initiative-S1:"
        		+ inList.get().getInitiative()+"-S2:"
        		+ "Process-S1:"
        		+ processName+"-S2:"
        		+ "Project Owner-S1:"
        		+ ownerfinalName+"-S2:"
        		+ "Process Owner-S1:"
        		+ processownerfinalName+"-S2:"
        		+ "Process ID-S1:"
        		+ project.getProcess()+"-S2:"
        		+ "Start Date-S1:"
        		+ startDate+"-S2:"
        		+ " Resources-S1:"
        		+ resourcesCount+"-S2:"
        		+ "End Date-S1:"
        		+ endDate+"-S2:"
        		+ "Project Health-S1:"
        		+ project.getProjectHealth()+"-S2:"
        		+ "Progress Percentage-S1:"
        		+ project.getProjectPercentage()+"%-S2:"
        		+ "Efforts Spent-S1:"
        		+ project.getEffortsSpent()+"H-S2:"
        		+ "Project Priority-S1:"
        		+ project.getPriority()+"-S2:"
        		+ "Project Purpose-S1:"
        		+ project.getProjectPurpose()+"-S2:"
        		+ "Status-S1:"
        		+ project.getStatus()+"-S2";
        //System.out.println("String " +data);
        String str[] = data.split(":");
        
        for(int i = 0;i<str.length;i++) {
        	 //System.out.println("String array " +str[i]);
        	String params[] = str[i].split("-");
        	if(i%2 == 0)
        	row = spreadsheet.createRow((i/2)+1);	
        	cell = row.createCell(i%2);
        	cell.setCellValue(params[0]);
        	if(params[1].equals("S1"))
        		cell.setCellStyle(style1);
        	else
        		cell.setCellStyle(style2);
        	
        }
        
        for (int i = 0; i <= str.length; i++) {
			spreadsheet.autoSizeColumn(i);
		}
       
      //Tasks Sheet
        log.debug("creating tasks sheet");
        int cellIndex =0,rowIndex = 0;
        XSSFSheet tasksSheet = workbook.createSheet(" Tasks ");
		row = tasksSheet.createRow(rowIndex++);
		 cell = row.createCell(0);
        cell.setCellValue("Task Details");
        cell.setCellStyle(headStyle);
        tasksSheet.addMergedRegion(new CellRangeAddress(0,0,0,10));
        
			  row = tasksSheet.createRow(rowIndex++); 
			  cell = row.createCell(cellIndex++);
			  cell.setCellValue("Task Name"); 
			  cell.setCellStyle(columnHeaderStyle);
			  
			  cell = row.createCell(cellIndex++); 
			  cell.setCellValue("Category");
			  cell.setCellStyle(columnHeaderStyle);
			  
			  cell = row.createCell(cellIndex++); 
			  cell.setCellValue("Assignee");
			  cell.setCellStyle(columnHeaderStyle);
			  
			  cell = row.createCell(cellIndex++); 
			  cell.setCellValue("Start Date");
			  cell.setCellStyle(columnHeaderStyle);
			  
			  cell = row.createCell(cellIndex++); 
			  cell.setCellValue("End Date");
			  cell.setCellStyle(columnHeaderStyle);
			 
			  cell = row.createCell(cellIndex++); 
			  cell.setCellValue("Status");
			  cell.setCellStyle(columnHeaderStyle);
			  
			  cell = row.createCell(cellIndex++); 
			  cell.setCellValue("Priority");
			  cell.setCellStyle(columnHeaderStyle);
			  
			  cell = row.createCell(cellIndex++); 
			  cell.setCellValue("Summary");
			  cell.setCellStyle(columnHeaderStyle);
			  
			  cell = row.createCell(cellIndex++); 
			  cell.setCellValue("Description");
			  cell.setCellStyle(columnHeaderStyle);
			  
			  cell = row.createCell(cellIndex++); 
			  cell.setCellValue("Percentage Completed");
			  cell.setCellStyle(columnHeaderStyle);
			  
			  cell = row.createCell(cellIndex++); 
			  cell.setCellValue("Attachments");
			  cell.setCellStyle(columnHeaderStyle);
		
			  log.debug("inserting data into tasks sheet");
			  for(Tasks task : project.getTasks()) {
				  List<FilesMetaData> filesInfo = filesMetaDataRepository.findByProjectIdAndTaskId(projectId,task.getId());
				  String filename = "NA";
				  
				  for(FilesMetaData file : filesInfo) {
					  filename += !filename.equalsIgnoreCase("NA") ? ", "+file.getFileName():file.getFileName();
				  }
				  
				  String email = task.getResources();
					
					String queryFirstName = "SELECT first_name\r\n"
							+ "FROM public.users\r\n"
							+ "where user_id = "+"'"+email+"'";
					String firstName = jdbcTemplate.queryForObject(queryFirstName, String.class);
					
					String queryLastName = "SELECT last_name\r\n"
							+ "FROM public.users\r\n"
							+ "where user_id = "+"'"+email+"'";
					String lastName = jdbcTemplate.queryForObject(queryLastName, String.class);
					String finalName = firstName+" "+lastName;
				  
				  startDate =sd.format(task.getStartDate());
			      endDate = sd.format(task.getEndDate());
				  row = tasksSheet.createRow(rowIndex++); 
				  cellIndex =0;
				  
				  cell = row.createCell(cellIndex++); 
				  cell.setCellValue(task.getTaskName());
				  cell.setCellStyle(borderStyle);
				  
				  cell = row.createCell(cellIndex++); 
				  cell.setCellValue(task.getTaskCategory());
				  cell.setCellStyle(borderStyle);
				  
				  cell = row.createCell(cellIndex++); 
				  cell.setCellValue(finalName);
				  cell.setCellStyle(borderStyle);
				  
				  cell = row.createCell(cellIndex++); 
				  cell.setCellValue(startDate);
				  cell.setCellStyle(borderStyle);
				  
				  cell = row.createCell(cellIndex++); 
				  cell.setCellValue(endDate);
				  cell.setCellStyle(borderStyle);
				  
				  cell = row.createCell(cellIndex++); 
				  cell.setCellValue(task.getStatus());
				  cell.setCellStyle(borderStyle);
				  
				  cell = row.createCell(cellIndex++); 
				  cell.setCellValue(task.getPriority());
				  cell.setCellStyle(borderStyle);
				  
				  cell = row.createCell(cellIndex++); 
				  cell.setCellValue(task.getSummary() != null ?task.getSummary():"NA");
				  cell.setCellStyle(borderStyle);
				  
				  cell = row.createCell(cellIndex++); 
				  cell.setCellValue(task.getDescription() != null ? task.getDescription() : "NA");
				  cell.setCellStyle(borderStyle);
				  
				  cell = row.createCell(cellIndex++); 
				  cell.setCellValue(task.getPercentageComplete() +"%");
				  cell.setCellStyle(borderStyle);
				  
				  cell = row.createCell(cellIndex++); 
				  cell.setCellValue(filename);
				  cell.setCellStyle(borderStyle);
				  
				  
			  }
		
        for (int i = 0; i <= 10; i++) {
        	tasksSheet.autoSizeColumn(i);
		}
        
      //Resources Sheet
        
        log.debug("creating resources sheet");
        rowIndex = 0;
        cellIndex = 0;
        XSSFSheet resourcesSheet = workbook.createSheet(" Resources ");
		row = resourcesSheet.createRow(rowIndex++);
		cell = row.createCell(0);
        cell.setCellValue("Resources");
        cell.setCellStyle(headStyle);
        resourcesSheet.addMergedRegion(new CellRangeAddress(0,0,0,4));
        
        row = resourcesSheet.createRow(rowIndex++); 
		  cell = row.createCell(cellIndex++);
		  cell.setCellValue("Name"); 
		  cell.setCellStyle(columnHeaderStyle);
		  
		  cell = row.createCell(cellIndex++); 
		  cell.setCellValue("Role");
		  cell.setCellStyle(columnHeaderStyle);
		  
		  cell = row.createCell(cellIndex++); 
		  cell.setCellValue("Email");
		  cell.setCellStyle(columnHeaderStyle);
		  
		  cell = row.createCell(cellIndex++); 
		  cell.setCellValue("Access");
		  cell.setCellStyle(columnHeaderStyle);
		  
		  cell = row.createCell(cellIndex++); 
		  cell.setCellValue("Last Active");
		  cell.setCellStyle(columnHeaderStyle);
		  
		  log.debug("inserting data into resources sheet");
		  
		  for(Resources resource : project.getResource()) {
			  String lastActive = null;
			  
			  String email = resource.getResource();
				String s = "SELECT id\r\n"
						+ "FROM public.users\r\n"
						+ "where user_id = "+"'"+email+"'";
				Integer id=jdbcTemplate.queryForObject(s, Integer.class);
				
				String queryFirstName = "SELECT first_name\r\n"
						+ "FROM public.users\r\n"
						+ "where user_id = "+"'"+email+"'";
				String firstName = jdbcTemplate.queryForObject(queryFirstName, String.class);
				
				String queryLastName = "SELECT last_name\r\n"
						+ "FROM public.users\r\n"
						+ "where user_id = "+"'"+email+"'";
				String lastName = jdbcTemplate.queryForObject(queryLastName, String.class);
				String finalName = firstName+" "+lastName;
				String sqlSelect="SELECT created_at\r\n"
						+ "FROM public.user_session\r\n"
						+ "where user_id = "+"'"+id+"'"+" ORDER BY created_at DESC LIMIT 1";
				
				Date date = null;
			
					try {
						LocalDateTime datetime = jdbcTemplate.queryForObject(sqlSelect, LocalDateTime.class);
						LocalDateTime activeDate = TimezoneConverter.getLocalDateTime(datetime, timezone);
						log.debug("last active " +activeDate);
						 date = Date
						          .from((activeDate.atZone(ZoneId.systemDefault())
						          .toInstant()));
								   lastActive = sd.format(date);
					} catch (Exception e) {
						// TODO Auto-generated catch block
						String errorMsg = e.getMessage();
						log.error("Error while getting Last active in Resourcs : " +errorMsg);
					}
					
				
				
			  
				 String queryRole ="SELECT string_agg(name,' , ') FROM public.roles where role_id in (SELECT role_id FROM public.user_application_roles where user_id='"+email+"')";
				 String roles = jdbcTemplate.queryForObject(queryRole, String.class);
			  
			  
			  
			  row = resourcesSheet.createRow(rowIndex++); 
			  cellIndex =0;
			  
			  cell = row.createCell(cellIndex++); 
			  cell.setCellValue(finalName);
			  cell.setCellStyle(borderStyle);
			  
			  cell = row.createCell(cellIndex++); 
			  cell.setCellValue(roles);
			  cell.setCellStyle(borderStyle);
			  
			  cell = row.createCell(cellIndex++); 
			  cell.setCellValue(resource.getResource());
			  cell.setCellStyle(borderStyle);
			  
			  cell = row.createCell(cellIndex++); 
			  cell.setCellValue(resource.getAccess() != null ? resource.getAccess() : "NA");
			  cell.setCellStyle(borderStyle);
			  
			  cell = row.createCell(cellIndex++); 
			  cell.setCellValue(lastActive != null ? lastActive :"NA");
			  cell.setCellStyle(borderStyle);
		  }
		  
		  for (int i = 0; i <= 4; i++) {
			  resourcesSheet.autoSizeColumn(i);
			}
		  
         //Documents sheet
		  log.debug("creating documents sheet");
		  
		  Pageable sortedByDateDesc = PageRequest.of(0, 5, Sort.by("uploaded_date").descending());
			List<FilesMetaData> filesInfo = filesMetaDataRepository.findPaged(sortedByDateDesc, projectId);	
		  
		    rowIndex = 0;
	        cellIndex = 0;
	        XSSFSheet documentsSheet = workbook.createSheet(" Documents ");
			row = documentsSheet.createRow(rowIndex++);
			cell = row.createCell(0);
	        cell.setCellValue("Documents In Project");
	        cell.setCellStyle(headStyle);
	        documentsSheet.addMergedRegion(new CellRangeAddress(0,0,0,6));
	        
	        row = documentsSheet.createRow(rowIndex++); 
			  cell = row.createCell(cellIndex++);
			  cell.setCellValue("Category"); 
			  cell.setCellStyle(columnHeaderStyle);
			  
			  cell = row.createCell(cellIndex++); 
			  cell.setCellValue("File Name");
			  cell.setCellStyle(columnHeaderStyle);
			  
			  cell = row.createCell(cellIndex++); 
			  cell.setCellValue("File Size");
			  cell.setCellStyle(columnHeaderStyle);
			  
			  cell = row.createCell(cellIndex++); 
			  cell.setCellValue("Uploaded Date");
			  cell.setCellStyle(columnHeaderStyle);
			  
			  cell = row.createCell(cellIndex++); 
			  cell.setCellValue("Uploaded by");
			  cell.setCellStyle(columnHeaderStyle);
			  
			  cell = row.createCell(cellIndex++); 
			  cell.setCellValue("Comments");
			  cell.setCellStyle(columnHeaderStyle);
			  
			  cell = row.createCell(cellIndex++); 
			  cell.setCellValue("Download Link");
			  cell.setCellStyle(columnHeaderStyle);
			  
			  log.debug("inserting data into documents sheet");
			  for(FilesMetaData metaData : filesInfo) {
				  
				  String email = metaData.getUploadedBy();
					
					String queryFirstName = "SELECT first_name\r\n"
							+ "FROM public.users\r\n"
							+ "where user_id = "+"'"+email+"'";
					String firstName = jdbcTemplate.queryForObject(queryFirstName, String.class);
					
					String queryLastName = "SELECT last_name\r\n"
							+ "FROM public.users\r\n"
							+ "where user_id = "+"'"+email+"'";
					String lastName = jdbcTemplate.queryForObject(queryLastName, String.class);
					String finalName = firstName+" "+lastName;
				  
				  
				  Date date = Date
		          .from((metaData.getUploadedDate().atZone(ZoneId.systemDefault())
		          .toInstant()));
				  String uploadedDate = sd.format(date);
				  
				  DecimalFormat dec = new DecimalFormat("0.00");
				  Double s = metaData.getFileSize().doubleValue()/1048576;
				  String fileSize = dec.format(s).concat("MB");
				 
				  row = documentsSheet.createRow(rowIndex++); 
				  cellIndex =0;
				  
				  cell = row.createCell(cellIndex++); 
				  cell.setCellValue(metaData.getCategory());
				  cell.setCellStyle(borderStyle);
				  
				  cell = row.createCell(cellIndex++); 
				  cell.setCellValue(metaData.getFileName());
				  cell.setCellStyle(borderStyle);
				  
				  cell = row.createCell(cellIndex++); 
				  cell.setCellValue(fileSize);
				  cell.setCellStyle(borderStyle);
				  
				  cell = row.createCell(cellIndex++); 
				  cell.setCellValue(uploadedDate);
				  cell.setCellStyle(borderStyle);
				  
				  cell = row.createCell(cellIndex++); 
				  cell.setCellValue(finalName);
				  cell.setCellStyle(borderStyle);
				  
				  cell = row.createCell(cellIndex++); 
				  cell.setCellValue(metaData.getComments() != null ? metaData.getComments() : "NA");
				  cell.setCellStyle(borderStyle);
				  
				  cell = row.createCell(cellIndex++); 
				  cell.setCellValue("NA");
				  cell.setCellStyle(borderStyle);
				  
				  
			  }
			  
			  for (int i = 0; i <= 6; i++) {
				  documentsSheet.autoSizeColumn(i);
				}
        
			  log.debug("creating excel sheet in temp folder");
			  
				File file = File.createTempFile("projectdetails", ".xlsx");
				log.info("save the file location"  +file.getAbsolutePath());
				log.debug("File Path" + file.getAbsolutePath());
				FileOutputStream out = new FileOutputStream(file);
				workbook.write(out);
				out.close();
				log.debug("moving the file into convertion of base64 string");
				String encryptedString = encodeFileToBase64(file);
				log.debug("encryptedString  " +encryptedString);
				//System.out.println("encrypted " + encryptedString);
				response.put("encryptedString", encryptedString);
				response.put("message", "Project details exported successfully !!");
				return response;
	}

	private String encodeFileToBase64(File file) {
		try {
			byte[] fileContent = Files.readAllBytes(file.toPath());
			return Base64.getEncoder().encodeToString(fileContent);
		} catch (IOException e) {
			throw new IllegalStateException("could not encode file " + file, e);
		}
	}

	public HikariDataSource getDatasoureConfig() {
		HikariDataSource ds = new HikariDataSource();
		ds.setUsername(envusername);
		ds.setPassword(envpassword);
		String url = "jdbc:postgresql://" + environment + ":5432/" + envdb + "?currentSchema=public";
		ds.setJdbcUrl(url);
		ds.setIdleTimeout(6000);
        ds.setMaxLifetime(60000);
        ds.setMinimumIdle(0);
        ds.setMaximumPoolSize(5);
		ds.setDriverClassName("org.postgresql.Driver");
		ds.setIdleTimeout(6000);
		ds.setMaxLifetime(60000);
		ds.setMinimumIdle(0);
		ds.setMaximumPoolSize(5);
		return ds;
	}
	
	@Override
	public Map<String, Object> exportProcessDesignDocument(ProcessDesignDocument request, String timezone) throws IOException, InvalidFormatException
	{	
		Map<String, Object> response = new HashMap<>();
		String logo = processUnderstandingRepo.findlogo(1L);
		XWPFDocument document = new XWPFDocument();
		//FileOutputStream out = new FileOutputStream(new File("D:\\docs\\pdd.docx"));
	    List<ProcessUnderstanding> undlist =  processUnderstandingRepo.findByProjectId(request.getProjectId());
	    XWPFParagraph headerparagraph = document.createParagraph();  
	    headerparagraph.setAlignment(ParagraphAlignment.CENTER);  
	    XWPFRun logoimage = headerparagraph.createRun();
	    InputStream logois = new ByteArrayInputStream(Base64Utils.decodeFromString(logo));
	    logoimage.addPicture(logois, XWPFDocument.PICTURE_TYPE_PNG, "logo.png", Units.toEMU(400), Units.toEMU(100));
	    logoimage.addBreak();
	    logoimage.addBreak();
	    logoimage.addBreak();
		XWPFRun Header = headerparagraph.createRun();
		Header.setBold(true); 
		Header.setText("Process Design Document");
		Header.setFontSize(14);
		Header.addBreak();
		Header.addBreak();
		XWPFParagraph paragraph = document.createParagraph(); 
		XWPFRun field1 = paragraph.createRun();
		field1.setBold(true); 
		field1.setText("Business Challenge:");
		field1.setFontSize(12);
		field1.addBreak();
		XWPFRun businessChallenge = paragraph.createRun();
		businessChallenge.setBold(false); 
		businessChallenge.setText(undlist.get(0).getBusinessChallenge());
		businessChallenge.setFontSize(12);
		businessChallenge.addBreak();
		businessChallenge.addBreak();
		XWPFRun field2 = paragraph.createRun();
		field2.setBold(true); 
		field2.setFontSize(12);
		field2.setText("Purpose of Automation:");
		field2.addBreak(); 
		XWPFRun purpose = paragraph.createRun();
		purpose.setBold(false); 
		purpose.setFontSize(12);
		purpose.setText(undlist.get(0).getPurpose());
		purpose.addBreak();
		purpose.addBreak();
		XWPFRun bpmn = paragraph.createRun();
		bpmn.setBold(true); 
		bpmn.setText("As-Is Process: " + request.getAsisprocessName() + " (V" + request.getVersion() +".0)");
		bpmn.setFontSize(12);
		bpmn.addBreak();
		bpmn.addBreak();
		String[] processimagelist = request.getAsisprocessImage().split(",");
		InputStream is = new ByteArrayInputStream(Base64Utils.decodeFromString(processimagelist[1].toString()));
		bpmn.addPicture(is, XWPFDocument.PICTURE_TYPE_PNG, "as-is process.png", Units.toEMU(500), Units.toEMU(100));
		bpmn.addBreak();
		bpmn.addBreak();
		List<ProcessQuestionnaire> list =  processQuestionnaireRepo.findByProjectId(request.getProjectId());
		XWPFRun processquestionnaire = paragraph.createRun();
		processquestionnaire.setBold(true); 
		processquestionnaire.setText("Process Questionnaire:");
		processquestionnaire.setFontSize(12);
		processquestionnaire.addBreak(); 
		XWPFTable processquestionnairetable = document.createTable();
		processquestionnairetable.setWidth("100%");
		XWPFTableRow tableRow0 = processquestionnairetable.getRow(0);
		tableRow0.getCell(0).removeParagraph(0);
		XWPFRun snorun = tableRow0.getCell(0).addParagraph().createRun();
        snorun.setBold(true);
        snorun.setText("S.No");
        tableRow0.getCell(0).getParagraphs().get(0).setAlignment(ParagraphAlignment.CENTER);
		XWPFRun questionrun = tableRow0.addNewTableCell().addParagraph().createRun();
		questionrun.setBold(true);
		questionrun.setText("Question");
		tableRow0.getCell(1).getParagraphs().get(0).setAlignment(ParagraphAlignment.CENTER);
		XWPFRun answerrun = tableRow0.addNewTableCell().addParagraph().createRun();
		answerrun.setBold(true);
		answerrun.setText("Answer");
		tableRow0.getCell(2).getParagraphs().get(0).setAlignment(ParagraphAlignment.CENTER);
		int i=1;
		for(ProcessQuestionnaire x: list)
		{
			 XWPFTableRow tableRow= processquestionnairetable.createRow();
			 tableRow.getCell(0).setText(String.valueOf(i));
			 tableRow.getCell(0).getParagraphs().get(0).setAlignment(ParagraphAlignment.CENTER);
			 tableRow.getCell(1).setText(x.getQuestion());
			 tableRow.getCell(2).setText(x.getAnswer());
			 i++;
		}
		
		XWPFParagraph paragraph1 = document.createParagraph(); 
		XWPFRun space1 = paragraph1.createRun();
		space1.setText("");
		space1.addBreak();
		space1.addBreak();
		XWPFRun bpmn2 = paragraph1.createRun();
		bpmn2.setBold(true); 
		bpmn2.setText("To-Be Process: " + request.getTobeprocessName() + " (V" + request.getVersion() +".0)");
		bpmn2.setFontSize(12);
		bpmn2.addBreak();
		bpmn2.addBreak();
		String[] processimagelist2 = request.getTobeprocessImage().split(",");
		InputStream isl = new ByteArrayInputStream(Base64Utils.decodeFromString(processimagelist2[1].toString()));
		bpmn2.addPicture(isl, XWPFDocument.PICTURE_TYPE_PNG, "to-be process.png", Units.toEMU(500), Units.toEMU(100));
		bpmn2.addBreak();
		bpmn2.addBreak();
		List<RpaDesign> rpadesignList = rpaDesignRepo.findByProjectId(request.getProjectId());
		XWPFRun rpadesign = paragraph1.createRun();
		rpadesign.setBold(true); 
		rpadesign.setText("Rpa Design:");
		rpadesign.setFontSize(12);
		rpadesign.addBreak();
		XWPFTable rpadesignTable = document.createTable();
		rpadesignTable.setWidth("100%");
		XWPFTableRow rtableRow0= rpadesignTable.getRow(0);
		rtableRow0.getCell(0).removeParagraph(0);
		XWPFRun srun = rtableRow0.getCell(0).addParagraph().createRun();
		srun.setBold(true);
		srun.setText("S.No");
		rtableRow0.getCell(0).getParagraphs().get(0).setAlignment(ParagraphAlignment.CENTER);
		XWPFRun stepsrun = rtableRow0.addNewTableCell().addParagraph().createRun();
		stepsrun.setBold(true);
		stepsrun.setText("Steps");
		rtableRow0.getCell(1).getParagraphs().get(0).setAlignment(ParagraphAlignment.CENTER);
		XWPFRun Descriptionrun = rtableRow0.addNewTableCell().addParagraph().createRun();
		Descriptionrun.setBold(true);
		Descriptionrun.setText("Description");
		rtableRow0.getCell(2).getParagraphs().get(0).setAlignment(ParagraphAlignment.CENTER);
		XWPFRun Configurationrun = rtableRow0.addNewTableCell().addParagraph().createRun();
		Configurationrun.setBold(true);
		Configurationrun.setText("Configuration");
		rtableRow0.getCell(3).getParagraphs().get(0).setAlignment(ParagraphAlignment.CENTER);
		int j=1;
		for(RpaDesign x: rpadesignList)
		{
			 XWPFTableRow rtableRow= rpadesignTable.createRow();
			 rtableRow.getCell(0).setText(String.valueOf(j));
			 rtableRow.getCell(0).getParagraphs().get(0).setAlignment(ParagraphAlignment.CENTER);
			 rtableRow.getCell(1).setText(x.getSteps());
			 rtableRow.getCell(2).setText(x.getDescription());
			 rtableRow.getCell(3).setText(x.getConfiguration());
			 j++;
		}
		XWPFParagraph paragraph2 = document.createParagraph();
		XWPFRun space2 = paragraph2.createRun();
		space2.setText("");
		space2.addBreak();
		space2.addBreak();
		//FileInputStream is = new FileInputStream(imgFile);
		//document.write(out);
        // out.close();
        //return null;
		
		
        File file = File.createTempFile("ProjectDesignDocument", ".docx");
		log.info("save the file location"  +file.getAbsolutePath());
		log.debug("File Path:" + file.getAbsolutePath());
		FileOutputStream out = new FileOutputStream(file);
		document.write(out);
		out.close();
		String encryptedString = encodeFileToBase64(file);
		log.debug("Document:" +encryptedString);
		response.put("data", encryptedString);
		response.put("message", "ProjectDesignDocument Exported Successfully");
		return response;
		
	}
	
	@Override
	public int verifyUserRoleToCreateNewProgram() {
		log.info("START : Verifying User Role to add new Programs");
		String userId = Utils.getUserIdFromContext();
		String userName =Utils.getUserName();
				
		String token = request.getHeader("Authorization").replace("Bearer ", "");
		String authKey = request.getHeader("authKey");
		//String url = "http://authdev.epsoftinc.in/authorizationservice/api/v1/user/role/userId/"+userId;
		String url = roleURL+userId;
		
		RestTemplate restTemplate = new RestTemplate();
		HttpHeaders headers = new HttpHeaders();
		headers.set("Accept", MediaType.APPLICATION_JSON_VALUE);
		headers.setBearerAuth(token);
		headers.set("authKey", authKey);
		UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(url);
		org.springframework.http.HttpEntity<?> entity = new org.springframework.http.HttpEntity<>(headers);
		String uri = builder.build().encode().toString();
		uri = uri.replace("%20", " ");
		org.springframework.http.HttpEntity<String> response = restTemplate.exchange(uri, HttpMethod.GET, entity,
		String.class);
				
		JSONObject objJsonObject = new JSONObject(response.getBody().toString());
		JSONArray jsonArray = (JSONArray)objJsonObject.get("message");
		String userRole =null;
		for (Object o : jsonArray) {
			JSONObject jsonLineItem = (JSONObject) o;
			userRole = jsonLineItem.getString("displayName");
		}
		int userProjectCount =0;
		if(userRole.contains("User")) {
			userProjectCount = programsRepository.getCreatedProgramCount(userName);
		}
		return userProjectCount;
		}
	
	
	 public Map<String, Object> exportPDDwithTemplate(ProcessDesignDocumentTempalate processDesignDocumentTempalate) {
         try {
            InputStream temp = processDesignDocumentTempalate.getFile().getInputStream();
            XWPFDocument documenttemplate = new XWPFDocument(temp);
            XWPFHeaderFooterPolicy  tempaltepolicy = new XWPFHeaderFooterPolicy(documenttemplate);
            List<XWPFHeader> hlist = documenttemplate.getHeaderList();
            String headerText = tempaltepolicy.getDefaultHeader().getText();
            String FooterText = tempaltepolicy.getDefaultFooter().getText();
            List<XWPFPictureData> pics =  documenttemplate.getAllPictures();
            InputStream logois = new ByteArrayInputStream(pics.get(0).getData());
            temp.close();
            Map<String, Object> response = new HashMap<>();
            XWPFDocument document = new XWPFDocument();
            CTSectPr sectPr = document.getDocument().getBody().addNewSectPr();
    		XWPFHeaderFooterPolicy policy = new XWPFHeaderFooterPolicy(document, sectPr);
     		//FileOutputStream out = new FileOutputStream(new File("D:\\templatedocs\\pddtemplate.docx"));
     		CTP ctpHeader = CTP.Factory.newInstance();
	        CTR ctrHeader = ctpHeader.addNewR();
		    CTText ctHeader = ctrHeader.addNewT();
		    ctHeader.setStringValue(headerText);	
		    XWPFParagraph headerParagraph = new XWPFParagraph(ctpHeader, document);
	        XWPFParagraph[] parsHeader = new XWPFParagraph[1];
	        parsHeader[0] = headerParagraph;
	        policy.createHeader(XWPFHeaderFooterPolicy.DEFAULT, parsHeader);
	        CTP ctpFooter = CTP.Factory.newInstance();
			CTR ctrFooter = ctpFooter.addNewR();
			CTText ctFooter = ctrFooter.addNewT();
			ctFooter.setStringValue(FooterText);	
			XWPFParagraph footerParagraph = new XWPFParagraph(ctpFooter, document);
		    XWPFParagraph[] parsFooter = new XWPFParagraph[1];
		    parsFooter[0] = footerParagraph;
			policy.createFooter(XWPFHeaderFooterPolicy.DEFAULT, parsFooter);
     	    List<ProcessUnderstanding> undlist =  processUnderstandingRepo.findByProjectId(processDesignDocumentTempalate.getProjectId());
     	    XWPFParagraph headerparagraph = document.createParagraph();  
     	    headerparagraph.setAlignment(ParagraphAlignment.CENTER);  
     	    XWPFRun logoimage = headerparagraph.createRun();
     	   // InputStream logois = new ByteArrayInputStream(pics.get(0).getData());
     	    logoimage.addPicture(logois, XWPFDocument.PICTURE_TYPE_PNG, "logo.png", Units.toEMU(400), Units.toEMU(100));
     	    logoimage.addBreak();
     	    logoimage.addBreak();
     	    logoimage.addBreak();
     		XWPFRun Header = headerparagraph.createRun();
     		Header.setBold(true); 
     		Header.setText("Process Design Document");
     		Header.setFontSize(14);
     		Header.addBreak();
     		Header.addBreak();
     		XWPFParagraph paragraph = document.createParagraph(); 
     		XWPFRun field1 = paragraph.createRun();
     		field1.setBold(true); 
     		field1.setText("Business Challenge:");
     		field1.setFontSize(12);
     		field1.addBreak();
     		XWPFRun businessChallenge = paragraph.createRun();
     		businessChallenge.setBold(false); 
     		businessChallenge.setText(undlist.get(0).getBusinessChallenge());
     		businessChallenge.setFontSize(12);
     		businessChallenge.addBreak();
     		businessChallenge.addBreak();
     		XWPFRun field2 = paragraph.createRun();
     		field2.setBold(true); 
     		field2.setFontSize(12);
     		field2.setText("Purpose of Automation:");
     		field2.addBreak(); 
     		XWPFRun purpose = paragraph.createRun();
     		purpose.setBold(false); 
     		purpose.setFontSize(12);
     		purpose.setText(undlist.get(0).getPurpose());
     		purpose.addBreak();
     		purpose.addBreak();
     		List<ProcessQuestionnaire> list =  processQuestionnaireRepo.findByProjectId(processDesignDocumentTempalate.getProjectId());
     		XWPFRun processquestionnaire = paragraph.createRun();
     		processquestionnaire.setBold(true); 
     		processquestionnaire.setText("Process Questionnaire:");
     		processquestionnaire.setFontSize(12);
     		processquestionnaire.addBreak(); 
     		XWPFTable processquestionnairetable = document.createTable();
     		processquestionnairetable.setWidth("100%");
     		XWPFTableRow tableRow0 = processquestionnairetable.getRow(0);
     		tableRow0.getCell(0).removeParagraph(0);
     		XWPFRun snorun = tableRow0.getCell(0).addParagraph().createRun();
             snorun.setBold(true);
             snorun.setText("S.No");
             tableRow0.getCell(0).getParagraphs().get(0).setAlignment(ParagraphAlignment.CENTER);
     		XWPFRun questionrun = tableRow0.addNewTableCell().addParagraph().createRun();
     		questionrun.setBold(true);
     		questionrun.setText("Question");
     		tableRow0.getCell(1).getParagraphs().get(0).setAlignment(ParagraphAlignment.CENTER);
     		XWPFRun answerrun = tableRow0.addNewTableCell().addParagraph().createRun();
     		answerrun.setBold(true);
     		answerrun.setText("Answer");
     		tableRow0.getCell(2).getParagraphs().get(0).setAlignment(ParagraphAlignment.CENTER);
     		int i=1;
     		for(ProcessQuestionnaire x: list)
     		{
     			 XWPFTableRow tableRow= processquestionnairetable.createRow();
     			 tableRow.getCell(0).setText(String.valueOf(i));
     			 tableRow.getCell(0).getParagraphs().get(0).setAlignment(ParagraphAlignment.CENTER);
     			 tableRow.getCell(1).setText(x.getQuestion());
     			 tableRow.getCell(2).setText(x.getAnswer());
     			 i++;
     		}
     		
     		XWPFParagraph paragraph1 = document.createParagraph(); 
     		XWPFRun space1 = paragraph1.createRun();
     		space1.setText("");
     		space1.addBreak();
     		space1.addBreak();
     		
     		List<RpaDesign> rpadesignList = rpaDesignRepo.findByProjectId(processDesignDocumentTempalate.getProjectId());
     		XWPFRun rpadesign = paragraph1.createRun();
     		rpadesign.setBold(true); 
     		rpadesign.setText("Rpa Design:");
     		rpadesign.setFontSize(12);
     		rpadesign.addBreak();
     		XWPFTable rpadesignTable = document.createTable();
     		rpadesignTable.setWidth("100%");
     		XWPFTableRow rtableRow0= rpadesignTable.getRow(0);
     		rtableRow0.getCell(0).removeParagraph(0);
     		XWPFRun srun = rtableRow0.getCell(0).addParagraph().createRun();
     		srun.setBold(true);
     		srun.setText("S.No");
     		rtableRow0.getCell(0).getParagraphs().get(0).setAlignment(ParagraphAlignment.CENTER);
     		XWPFRun stepsrun = rtableRow0.addNewTableCell().addParagraph().createRun();
     		stepsrun.setBold(true);
     		stepsrun.setText("Steps");
     		rtableRow0.getCell(1).getParagraphs().get(0).setAlignment(ParagraphAlignment.CENTER);
     		XWPFRun Descriptionrun = rtableRow0.addNewTableCell().addParagraph().createRun();
     		Descriptionrun.setBold(true);
     		Descriptionrun.setText("Description");
     		rtableRow0.getCell(2).getParagraphs().get(0).setAlignment(ParagraphAlignment.CENTER);
     		XWPFRun Configurationrun = rtableRow0.addNewTableCell().addParagraph().createRun();
     		Configurationrun.setBold(true);
     		Configurationrun.setText("Configuration");
     		rtableRow0.getCell(3).getParagraphs().get(0).setAlignment(ParagraphAlignment.CENTER);
     		int j=1;
     		for(RpaDesign x: rpadesignList)
     		{
     			 XWPFTableRow rtableRow= rpadesignTable.createRow();
     			 rtableRow.getCell(0).setText(String.valueOf(j));
     			 rtableRow.getCell(0).getParagraphs().get(0).setAlignment(ParagraphAlignment.CENTER);
     			 rtableRow.getCell(1).setText(x.getSteps());
     			 rtableRow.getCell(2).setText(x.getDescription());
     			 rtableRow.getCell(3).setText(x.getConfiguration());
     			 j++;
     		}
     		XWPFParagraph paragraph2 = document.createParagraph();
     		XWPFRun space2 = paragraph2.createRun();
     		space2.setText("");
     		space2.addBreak();
     		space2.addBreak();
     		XWPFRun bpmn = paragraph2.createRun();
     		bpmn.setBold(true); 
     		bpmn.setText("Process: " + processDesignDocumentTempalate.getProcessName() + " (V" + processDesignDocumentTempalate.getVersion() +".0)");
     		bpmn.setFontSize(12);
     		bpmn.addBreak();
     		bpmn.addBreak();
     		bpmn.addBreak();
     		//FileInputStream is = new FileInputStream(imgFile);
     		String[] processimagelist = processDesignDocumentTempalate.getProcessImage().split(",");
     		InputStream is = new ByteArrayInputStream(Base64Utils.decodeFromString(processimagelist[1].toString()));
     		bpmn.addPicture(is, XWPFDocument.PICTURE_TYPE_PNG, "process.png", Units.toEMU(500), Units.toEMU(100));	
     		//document.write(out);
            //out.close();
            // return null;
     		
     		
             File file = File.createTempFile("ProjectDesignDocument", ".docx");
     		log.info("save the file location"  +file.getAbsolutePath());
     		log.debug("File Path:" + file.getAbsolutePath());
     		FileOutputStream out = new FileOutputStream(file);
     		document.write(out);
     		out.close();
     		String encryptedString = encodeFileToBase64(file);
     		log.debug("Document:" +encryptedString);
     		response.put("data", encryptedString);
     		response.put("message", "ProjectDesignDocument Exported Successfully");
     		return response;
     		

            
         } catch (Exception e) {
             e.printStackTrace();
         }
		return null;
     }

	
}
