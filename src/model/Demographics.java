package model;

import java.time.LocalDate;

/** One row of the demographics table (one per employee). */
public class Demographics {
    private int empID;
    private LocalDate dob;
    private String mobilePhone;
    private String emergencyContactName;
    private String emergencyContactMobile;

    public Demographics() { }

    public Demographics(int empID, LocalDate dob, String mobilePhone,
                        String emergencyContactName, String emergencyContactMobile) {
        this.empID = empID;
        this.dob = dob;
        this.mobilePhone = mobilePhone;
        this.emergencyContactName = emergencyContactName;
        this.emergencyContactMobile = emergencyContactMobile;
    }

    public int getEmpID() { return empID; }
    public void setEmpID(int empID) { this.empID = empID; }

    public LocalDate getDob() { return dob; }
    public void setDob(LocalDate dob) { this.dob = dob; }

    public String getMobilePhone() { return mobilePhone; }
    public void setMobilePhone(String mobilePhone) { this.mobilePhone = mobilePhone; }

    public String getEmergencyContactName() { return emergencyContactName; }
    public void setEmergencyContactName(String emergencyContactName) { this.emergencyContactName = emergencyContactName; }

    public String getEmergencyContactMobile() { return emergencyContactMobile; }
    public void setEmergencyContactMobile(String emergencyContactMobile) { this.emergencyContactMobile = emergencyContactMobile; }

    @Override
    public String toString() {
        return "DOB " + dob + ", mobile " + mobilePhone
             + ", emergency contact " + emergencyContactName + " (" + emergencyContactMobile + ")";
    }
}
