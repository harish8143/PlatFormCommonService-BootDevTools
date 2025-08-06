# EZFlow platform-common-service 

## Project Setup
## Dependencies

The `platform-common-service` depends on the `multi-tenancy` service. 
Follow the steps below to set up the project:

1. Clone Both services(multi-tenancy, platform-common-service) from the repository.

2. Open the projects in your preferred IDE and perform a Maven update.
	- Right-click `platform-common-service project` or `multi-tenancy`.
    - Select **Maven** -> **Update Project**.
    - Check the boxes for both projects and enable "Force Update".
    - Click **OK**.
    
3. Wait for the Maven update to complete.  

4. Build the `multi-tenancy` project
    - Right-click on the project.
    - Select **Run As** -> **Maven Build**.
    - Use the goal `clean install` and skip the test cases.
    - Click **Apply and Close**.
   
5. Build the `platform-common-service` project:
    - Right-click on the project.
    - Select **Run As** -> **Maven Build**.
    - Use the goal `clean install` and skip the test cases.
    - Click **Apply and Close**. 
    
6. Once the build is successful for both services.

7. Run the `platform-common-service` as a Spring Boot Application.
    - Right-click on the project.
    - Select **Run As** -> **Spring Boot App**.
    
## Additional Information
For further details and troubleshooting, contact the development team.    

