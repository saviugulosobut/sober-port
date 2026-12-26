package dev.sober.module;

import java.util.List;

public interface Status {
   String statusTitle();

   List<Status.Row> statusRows();

   String statusDescription();

   public record Row(String title, String detail, String badge, int badgeColor, String link) {
   }
}
