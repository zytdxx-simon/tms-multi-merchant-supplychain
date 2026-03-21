#!/bin/bash
#存放目录
BackupDir=/data/base-service/mysql/backup/backupfile
#数据库库名
DataBaseFm=fm
DataBaseFmXxlJob=fm_xxl_job
#日期命名
DateTag=`date +%Y%m%d`
#sql脚本名字
sqltag=$DataBaseFm'_'$DateTag'.'sql
#压缩文件名字
tartag=$sqltag'.'tar'.'gz
#备份
docker exec mysql-slave /usr/bin/mysqldump -h 127.0.0.1 -uroot -p123456 --databases $DataBaseFm $DataBaseFmXxlJob > $BackupDir/$sqltag 
#进行压缩并删除原文件
cd $BackupDir
tar -czf  $tartag $sqltag
rm -rf $sqltag
#定时清除文件，以访长期堆积占用磁盘空间(删除30天以前带有tar.gz文件)
find $BackupDir -mtime +30 -name '*.tar.gz' -exec rm -rf {} \;
