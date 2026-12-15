package com.mipt.portal1.model.searchTools;


import lombok.Getter;

import java.util.ArrayList;
import java.util.List;



public class SearchCondition {
    private List<Point> list=new ArrayList<>();
    @Getter
    public String name="";
    @Getter
    private String categ="";
    @Getter
    private String typePay="";
    public void deleteCondition(String column){
        if (column == null) return;
        for (int i=0;i<list.size();i++){
            if(column.equals(list.get(i).column())){
                list.remove(i);
                break;
            }
        }
        if (column=="category") categ="";
        else if (column=="title") name="";
        else typePay="";
        
        
    }
    public void addCondition(String column, String type){
        if (type ==null){
            return;
        }
        deleteCondition(column);
        if ("category".equals(column)) categ=type;
        else typePay=type;
        list.add(new Point(column," "+column+" ='"+type+"'"));
    }
    
    public void addSearch(String reg){
        if (reg==null) return;
        deleteCondition("title");
        list.add(new Point("title"," title ~* '^"+reg+".*'"));
        name=reg;
    }
    
    public String getSqlCommand(){
        var sql=new StringBuilder();
        if (list.size()==0){
            return "";
        }
        for (int i=0;i<list.size();i++){
            sql.append(" AND").append(list.get(i).cond());
            
        }
        return sql.toString();
    }
    
}
