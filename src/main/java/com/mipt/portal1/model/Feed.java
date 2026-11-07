package com.mipt.portal1.model;

import com.mipt.portal1.model.announcement.Announcement;

import java.util.List;

public class Feed {
    //DB service
    //DB items
    //DB events
    //current DB
    private List<Announcement> announcements;
    private User user;// need only rating?
    private final int RANGE = 50;
    private int leftMostIndex;
    private int rightMostIndex;
    private int currentAnnouncementIndex;

    public Feed(User user) {
        this.user = user;
        this.leftMostIndex = 0;
        this.rightMostIndex = RANGE - 1;
        this.currentAnnouncementIndex = 0;
        changeAnnouncementType();
        showFirst();
    }

    private void clearConsole(){
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    public void showAnnouncement(int index){
        if(index > rightMostIndex){
            loadAnnouncementsFromDB((leftMostIndex + rightMostIndex) / 2, index);
        }
        clearConsole();
        final String leftHeaderMessage = "==================== PAGE ";
        final String rightHeaderMessage = " ====================\n";
        StringBuilder stringBuilder = new StringBuilder(leftHeaderMessage);
        stringBuilder.append(index + 1).append(rightHeaderMessage);
        stringBuilder.append(announcements.get(index - leftMostIndex).toDetailedString());
        System.out.println(stringBuilder.toString());
    }

    public void showCurrent(){
        showAnnouncement(currentAnnouncementIndex);
    }

    public void showNext(){
        showAnnouncement(currentAnnouncementIndex + 1);
    }

    public void showPrev(){
        showAnnouncement(currentAnnouncementIndex - 1);
    }

    public void showFirst(){
        showAnnouncement(0);
    }

    private void loadAnnouncementsFromDB(int startIndex, int currentIndex){
        // filter & load & sort data from DB
        // show depending on user's rating
        leftMostIndex = startIndex;
        rightMostIndex = startIndex + RANGE;
        currentAnnouncementIndex = currentIndex;
    }

    public void changeAnnouncementType(){
        // change current DB
        loadAnnouncementsFromDB(0, 0);
        showFirst();
    }

    public void changeFilterParams(){
        // change filter params
        loadAnnouncementsFromDB(leftMostIndex, currentAnnouncementIndex);
        showFirst();
    }
}
