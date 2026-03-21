#!/bin/bash
#存放目录
BackupDir=/data/mysqldataback/sqlback
#数据库库名
DataBaseFm=fruit
#DataBaseFmXxlJob=fm_xxl_job
#日期命名
DateTag=`date +%Y%m%d`
#sql脚本名字
sqltag=$DataBaseFm'_'$DateTag'.'sql
#压缩文件名字
tartag=$sqltag'.'tar'.'gz
#备份
/usr/bin/mysqldump -uroot -pZyt8051639 --complete-insert --databases $DataBaseFm > $BackupDir/$sqltag 
#进行压缩并删除原文件
cd $BackupDir
tar -czf  $tartag $sqltag

