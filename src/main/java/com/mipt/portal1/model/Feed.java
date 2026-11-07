package com.mipt.portal1.model;

import com.mipt.portal1.model.announcement.Announcement;

import java.util.ArrayList;
import java.util.List;

public class Feed {
    private List<Announcement> announcements;

    public Feed(List<Announcement> announcements) {
        this.announcements = new ArrayList<>(announcements);
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        for(Announcement announcement : announcements) stringBuilder.append(announcement.toString()).append("\n");
        return stringBuilder.toString();
    }
}
