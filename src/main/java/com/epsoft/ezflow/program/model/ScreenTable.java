package com.epsoft.ezflow.program.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
@Entity
@Table(name = "`ScreenTable`",schema = "`28b22b35-9dc5-4860-b5b5-559855d9618c`")
public class ScreenTable{
    static   String ScreenTable="ScreenTable";
    
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "`Screen_ID`")
    private long Screen_ID;
    @Column(name = "`Screen_Name`")
    private String Screen_Name;
    @Column(name = "`Table_Name`")
    private String Table_Name;
    @Column(name = "`Allow_Insert`")
    private boolean Allow_Insert;
    @Column(name = "`Allow_Edit`")
    private boolean Allow_Edit;
    @Column(name = "`Allow_Delete`")
    private boolean Allow_Delete;
    @Column(name = "`Show_As_Child`")
    private boolean Show_As_Child;
    @Column(name = "`Default_Sort`")
    private String Default_Sort;
    @Column(name = "`Default_Filter_Clause`")
    private String Default_Filter_Clause;
    @Column(name = "`Row_Count`")
    private int Row_Count;
    @Column(name = "`Preferences`")
    private String Preferences;
    @Column(name = "`Fields`")
    private String Fields;
    @Column(name = "`Status`")
    private boolean Status;
    @Column(name = "`Insights`")
    private String Insights;
    @Column(name = "`FormType`")
    private String FormType;
    
    @Column(name = "`ScreenType`")
    private String ScreenType;
    
    
    
    
    public String getScreenType() {
		return ScreenType;
	}
	public void setScreenType(String screenType) {
		ScreenType = screenType;
	}
	public long getScreen_ID() {
        return Screen_ID;
    }
    public void setScreen_ID(long screen_ID) {
        Screen_ID = screen_ID;
    }
    public String getScreen_Name() {
        return Screen_Name;
    }
    public void setScreen_Name(String screen_Name) {
        Screen_Name = screen_Name;
    }
    public String getTable_Name() {
        return Table_Name;
    }
    public void setTable_Name(String table_Name) {
        Table_Name = table_Name;
    }
    public boolean isAllow_Insert() {
        return Allow_Insert;
    }
    public void setAllow_Insert(boolean allow_Insert) {
        Allow_Insert = allow_Insert;
    }
    public boolean isAllow_Edit() {
        return Allow_Edit;
    }
    public void setAllow_Edit(boolean allow_Edit) {
        Allow_Edit = allow_Edit;
    }
    public boolean isAllow_Delete() {
        return Allow_Delete;
    }
    public void setAllow_Delete(boolean allow_Delete) {
        Allow_Delete = allow_Delete;
    }
    public boolean isShow_As_Child() {
        return Show_As_Child;
    }
    public void setShow_As_Child(boolean show_As_Child) {
        Show_As_Child = show_As_Child;
    }
    public String getDefault_Sort() {
        return Default_Sort;
    }
    public void setDefault_Sort(String default_Sort) {
        Default_Sort = default_Sort;
    }
    public String getDefault_Filter_Clause() {
        return Default_Filter_Clause;
    }
    public void setDefault_Filter_Clause(String default_Filter_Clause) {
        Default_Filter_Clause = default_Filter_Clause;
    }
    public int getRow_Count() {
        return Row_Count;
    }
    public void setRow_Count(int row_Count) {
        Row_Count = row_Count;
    }
    public String getPreferences() {
        return Preferences;
    }
    public void setPreferences(String preferences) {
        Preferences = preferences;
    }
    public String getFields() {
        return Fields;
    }
    public void setFields(String fields) {
        Fields = fields;
    }
    public boolean isStatus() {
        return Status;
    }
    public void setStatus(boolean status) {
        Status = status;
    }
    public String getInsights() {
        return Insights;
    }
    public void setInsights(String insights) {
        Insights = insights;
    }
    public String getFormType() {
        return FormType;
    }
    public void setFormType(String formType) {
        FormType = formType;
    }
    
    
    
public ScreenTable(long screen_ID, String screen_Name, String table_Name, boolean allow_Insert, boolean allow_Edit,
			boolean allow_Delete, boolean show_As_Child, String default_Sort, String default_Filter_Clause,
			int row_Count, String preferences, String fields, boolean status, String insights, String formType,
			String screenType) {
		super();
		Screen_ID = screen_ID;
		Screen_Name = screen_Name;
		Table_Name = table_Name;
		Allow_Insert = allow_Insert;
		Allow_Edit = allow_Edit;
		Allow_Delete = allow_Delete;
		Show_As_Child = show_As_Child;
		Default_Sort = default_Sort;
		Default_Filter_Clause = default_Filter_Clause;
		Row_Count = row_Count;
		Preferences = preferences;
		Fields = fields;
		Status = status;
		Insights = insights;
		FormType = formType;
		ScreenType = screenType;
	}


    public ScreenTable() {
        super();
    }
}