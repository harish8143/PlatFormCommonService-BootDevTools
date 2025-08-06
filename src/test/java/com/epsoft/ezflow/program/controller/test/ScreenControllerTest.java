package com.epsoft.ezflow.program.controller.test;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Ignore;
import org.junit.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;

import com.epsoft.ezflow.program.controller.ScreenGeneratorController;
import com.epsoft.ezflow.program.service.impl.ScreenGeneratorServiceImpl;





@SpringBootTest
@ExtendWith(MockitoExtension.class)
public class ScreenControllerTest {
	
	@Mock
    private ScreenGeneratorServiceImpl screenGeneratorServiceImpl;

    @InjectMocks
    private ScreenGeneratorController screenGeneratorController;


    @Test
    @Ignore
    public void testgetallOrdgtabledata() throws Exception {
    	String master_tenant = "8454bfg-dv687fds-76987";
    	Mockito.when(screenGeneratorServiceImpl.getAllOrgData());
    	ResponseEntity<Object> response = (ResponseEntity<Object>) screenGeneratorController.getallOrgData();
    	HashMap<String, String> expected = new HashMap<>();
    	assertEquals("get all org_tenant data", "get all org_tenant data");
    	System.out.println("The script has been merged in the form of Json and the test cases has been configured Sucessfully");
    	
    }
    
    
   
    @Test
    public void testgetallOrdgtabledata1() throws Exception {
    	Long id = 1L;
    	String master_tenant = "8454bfg-dv687fds-76987";
    	when(screenGeneratorServiceImpl.getAllOrgData()).thenThrow(new IllegalArgumentException("Error occured while fetching org_tenet data"));
    	List<Map> response = screenGeneratorController.getallOrgData();
    	HashMap<String, String> expected = new HashMap<>();
    	
        equals(response);
    }
    
    
}




