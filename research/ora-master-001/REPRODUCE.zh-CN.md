# 复核与本地重跑

从本 PR 的仓库根目录进入 research/ora-master-001。读取已发布的结果只需要带 sqlite3.deserialize 的 Python 3.11+ 和相邻的 ora-001 基线目录。

~~~powershell
py -3 tooling/progress.py
py -3 -c "import pathlib,hashlib; root=pathlib.Path('.'); rows=(root/'SHA256SUMS').read_text().splitlines(); assert all(hashlib.sha256((root/p).read_bytes()).hexdigest()==h for h,p in (s.split('  ',1) for s in rows)); print(len(rows),'files verified')"
py -3 tooling/progress.py --sqlite "$env:TEMP\mfqm-stage-a.sqlite"
~~~

最后一个路径须是新文件。合并库含原始 1,955 条 method 记录和基线关系视图，a_reviews、a_methods_delta、a_control_flow、a_claims、a_wiki_pages、a_wiki_fields、a_wiki_passages 等表保存增量。单独解压 ledger/stage-a.sqlite.gz 也可以查询全部增量表。例：

~~~sql
SELECT c.claim, c.wiki_passage, p.start_line, p.end_line,
       w.public_permalink, c.assertion_or_correction
FROM a_claims c JOIN a_wiki_passages p ON p.passage_key=c.wiki_passage
JOIN a_wiki_pages w ON w.page_key=p.page WHERE c.claim='C02';

SELECT x.method_id, r.pc, r.outcome, r.target, r.meaning
FROM a_methods_delta x JOIN a_control_flow r USING(method_id)
WHERE x.review='A03' ORDER BY CAST(r.pc AS INTEGER),r.outcome;
~~~

## 重新导入私人资料

原始 JAR、启动包、原纹理和本地 Wiki 全文数据库均由使用者本地保管。私有 Wiki 库保留每段原文、行号、模板原值及两个既有 CSV 的全部值，包括显式空值。公共段落索引对 XML 中解码后的文本使用 1 起始行号；字段序号按模板出现顺序和模板内参数顺序计算。Wiki 的 High、Low、N/A 不作数值换算。

~~~powershell
py -3 -m pip install mwparserfromhell==0.7.2 jawa==2.2.0
$starter = 'C:\Research\ORA_MASTER_001_start.zip'
$jar = 'C:\Research\MoreFunQuicksandMod-1.1.1-1.7.10.jar'
py -3 tooling/library.py --starter "$starter" --jar "$jar"
~~~

在工作副本导入会替换生成的文献索引与 private/wiki.sqlite。原始 JAR、ZIP 和 ORA-001 冻结数据库以只读方式打开。

## 专服与客户端

依照[ORA-001 运行环境准备](../ora-001/REPRODUCE.zh-CN.md)准备 Forge 10.13.4.1614、原版服务端、Java 8、JDK 17 和 47 项已固定的依赖。下面用 PowerShell 举例；本阶段实际 OS 是 Linux，Windows 尚未执行。每轮指定一个未存在的输出目录。

~~~powershell
$rt = '..\ora-001\private\runtime'
$common = @('--java','C:\Java\jre8\bin\java.exe','--javac','C:\Java\jdk-17\bin\javac.exe','--runtime',$rt,'--jar',$jar,'--server','C:\Research\minecraft_server.1.7.10.jar')
py -3 tooling/vanilla.py --forge "$rt\forge.jar" --client "$rt\vanilla.jar"
# 仅在同意 Minecraft EULA 后运行专服并传入 --accept-eula
py -3 lab/run.py @common --tentacles true --accept-eula --jungle-only --out private/jungle-only
py -3 lab/run.py @common --tentacles true --accept-eula --out private/run-on
py -3 lab/run.py @common --tentacles false --accept-eula --out private/run-off
py -3 lab/run.py @common --tentacles true --accept-eula --trace --out private/run-trace
py -3 tooling/trace.py --jar "$jar" --run private/run-trace
# 用 ORA-001 的 --save-template 从固定种子服务器另存模板，本次客户端只打开其临时副本
py -3 lab/run.py @common --tentacles true --template '..\ora-001\private\seed42' --out private/run-client
~~~

终版在同一区块的不同坐标分别放置三种材料。若要复核首版的布局问题，在独立工作副本的本目录内对 lab/StageA.java 应用 logs/pilot-fixture.patch（例如 patch -p0），再运行同一协议。调试器的本地 runtime-private.log 含运行时字节，只发布偏移、校验指纹与命中的边。JDI 调试端口绑定至回环。客户端需要能启动 LWJGL 的图形环境。

新输出目录的 game.log 保留实际时间、布局和事件。在终版专服中搜索 STAGE_A，按实验名称比较；客户端搜索 CLIENT_A_BLOB、CLIENT_A_TEXTURE 及完成标记。tooling/results.py 从本次已归档的九组原始日志重新执行验收，tooling/progress.py 将运行结果、分支、方法主键、Wiki 段落与全量基线关联。若未来接受新证据，请保留原有试验与反例，在独立分支增加记录。覆盖率 --write 用于维护已审阅增量，不是执行 Minecraft 的命令。

在 Git 工作副本中可执行下面的公开文件复核。使用本地提供的原件作哈希对照，审计输出只包含数量及校验结果。

~~~powershell
py -3 tooling/release_audit.py --tree HEAD --jar "$jar" --starter "$starter"
~~~
