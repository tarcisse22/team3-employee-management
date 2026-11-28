package model;

/** One row of the job_titles table. */
public class JobTitle {
    private int jobTitleID;
    private String title;

    public JobTitle() { }

    public JobTitle(int jobTitleID, String title) {
        this.jobTitleID = jobTitleID;
        this.title = title;
    }

    public int getJobTitleID() { return jobTitleID; }
    public void setJobTitleID(int jobTitleID) { this.jobTitleID = jobTitleID; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    @Override
    public String toString() { return title; }
}
