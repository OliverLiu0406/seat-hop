package com.seathop.dto;

import java.util.List;

import com.seathop.model.TimetableEntry;

public record GetTimetableEntriesResponse(List<TimetableEntry> timetableEntries) {

}
