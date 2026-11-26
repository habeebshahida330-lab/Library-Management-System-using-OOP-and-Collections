
public class IssueRecord {
    private int issueId;
    private int bookId;
    private int memberId;
    private String status;

    public IssueRecord(int issueId, int bookId, int memberId) {
        this.issueId = issueId;
        this.bookId = bookId;
        this.memberId = memberId;
        this.status = "Active";
    }

    public int getIssueId() {
        return issueId;
    }

    public int getBookId() {
        return bookId;
    }

    public int getMemberId() {
        return memberId;
    }

    public String getStatus() {
        return status;
    }

    public boolean isActive() {
        return status.equals("Active");
    }

    public void markReturned() {
        status = "Returned";
    }
}
