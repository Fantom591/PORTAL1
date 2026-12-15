package com.mipt.portal1.model.searchTools;


import java.util.ArrayList;
import java.util.List;

public class Sorting {
    private String sqlCommand = " ORDER BY";
    private List<Point> list = new ArrayList<>();
    private Boolean isTimeInAlf;
    private Boolean isRatingInAlf;
    public String getSortInfo(){
        String res="Сортировка:";
        for(Point p: list){
            if ("created_at".equals(p.column())){
                res=res+"Время: ";
                if (isTimeInAlf)res+="\nпо возрастанию";
                else res+="\nпо убыванию";
            }
            if ("rating".equals(p.column())){
                res=res+"Рейтинг: ";
                if (isRatingInAlf)res+="\nпо возрастанию";
                else res+="\nпо убыванию";
            }
        }
        return res;
    }
    public void deleteSort(String column) {
        for (int i = 0; i < list.size(); i++) {
            if (column.equals(list.get(i).column())) {
                list.remove(i);
                break;
            }
        }
    }
    
    public void addSort(String column, String type) {
        deleteSort(column);
        if ("created_at".equals(column)){
            if("ASC".equals(type)){
                isTimeInAlf=true;
            }else{
                isTimeInAlf=false;
            }
        }else{
            if("ASC".equals(type)){
                isRatingInAlf=true;
            }else{
                isRatingInAlf=false;
            }
        }
        list.add(new Point(column, " " + column + " " + type));
    }
    
    
    public String getSqlCommand() {
        var sql = new StringBuilder();
        if (list.size() == 0) {
            return "";
        }
        for (int i = 0; i < list.size(); i++) {
            sql.append(list.get(i).cond()).append(",");
        }
        return sql.toString();
    }
    
}
