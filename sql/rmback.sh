#!/bin/bash
#存放目录
BackupDir=/data/mysqldataback/sqlback
cd $BackupDir
rm -rf /data/mysqldataback/sqlback/*.sql
#定时清除文件，以访长期堆积占用磁盘空间(删除30天以前带有tar.gz文件)
find $BackupDir -mtime +30 -name '*.tar.gz' -exec rm -rf {} \;
