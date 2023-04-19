package com.hip.feedlistener.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class Reports {
	private String id;
	private String type;
	private String title;
	private String code;
	private String system;
	List<ReportContent> contents;
}
