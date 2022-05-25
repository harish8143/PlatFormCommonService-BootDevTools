package com.epsoft.ezflow.program.config;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class TimezoneConverter {

	public static LocalDateTime getLocalDateTime(LocalDateTime date, String targetZone) throws Exception {
		try {
			if(date == null) {
				return null;
			}
			else {
				final ZonedDateTime zonedtime = date.atZone(ZoneId.of("UTC"));
				final ZonedDateTime converted = zonedtime.withZoneSameInstant(ZoneId.of(targetZone));
				LocalDateTime time = converted.toLocalDateTime();
				return time;
			}
		} catch (Exception e) {
			throw new Exception();
		}
	}
	
	public static Long getLong(LocalDateTime date, String targetZone) throws Exception {
		try {
			if(date == null || date.toString().isEmpty()) {
				return null;
			}
			else {
				final ZonedDateTime zonedtime = date.atZone(ZoneId.of("UTC"));
				final ZonedDateTime converted = zonedtime.withZoneSameInstant(ZoneId.of(targetZone));
				LocalDateTime time = converted.toLocalDateTime();
				long sec = time.atZone(ZoneId.of(targetZone)).toEpochSecond();
				return sec;
			}
		} catch (Exception e) {
			throw new Exception();
		}
	}
}
