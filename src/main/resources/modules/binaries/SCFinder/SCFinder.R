#利用DECIPHER进行16s序列的物种鉴定

#首先检查所需的程序包是否安装，若没有安装，则将其安装
suppressMessages({
  if(!require("getopt", quietly = TRUE)){
    install.packages("getopt")
  }
  if (!requireNamespace("BiocManager", quietly=TRUE)){
    install.packages("BiocManager")
  }
  if(!require("DECIPHER", quietly = TRUE)){
    BiocManager::install("DECIPHER")
  }
  if(!require("Biostrings", quietly = TRUE)){
    BiocManager::install("Biostrings")
  }
})
#不打印加载程序包时的提示信息，但错误信息仍正常输出
suppressPackageStartupMessages({
  library(getopt)
  library(Biostrings)
  library(DECIPHER)
})


description = "SCFinder: Species classification and indentification based on DECIPHER using 16s rDNA sequence"

#定义一个矩阵，用于保存所需要的命令参数
spec = matrix(c(
  "version", "v", 0, "logical", "Print version information",
  "help", "h", 0, "logical", "Print help information",
  "trainSet", "d", 1, "character", "The path of train set, and default is \"SILVA_SSU_R138_2019.RData\"",
  "input", "i", 1, "character", "16s rDNA sequences file in fasta format",
  "output", "o", 1, "character", "The directory of output result file",
  "prefix", "p", 1, "character", "The prefix of the output result file"
  ), byrow = TRUE, ncol = 5)
#脚本运行到这里时，外部传递的参数会赋值给opt
opt = getopt(spec = spec)

#打印帮助信息并退出
if (!is.null(opt$help)) {
  cat(description, "\r\n", getopt(spec, usage = TRUE))
  quit(save = "no", status = 0)
}
if(!is.null(opt$version)){
  cat("1.2.0\r\n")
  quit(save = "no", status = 0)
}
#检查参数设置是否合法
if (is.null(opt$trainSet)) {
  cat("Missing parameters for train set\r\n")
  quit(save = "no", status = 0)
}
if (is.null(opt$input)) {
  cat("Missing parameters for input file\r\n")
  quit(save = "no", status = -1)
}
if (is.null(opt$output)) {
  cat("Missing parameters for output directory\r\n")
  quit(save = "no", status = -1)
}
if (is.null(opt$prefix)) {
  cat("Missing parameters for prefix of output file\r\n")
  quit(save = "no", status = -1)
}

#设置工作目录
load(opt$trainSet)

#创建DNA序列
dnaSet = readDNAStringSet(opt$input)
ids = IdTaxa(dnaSet, trainingSet, strand = "top", processors = 12, verbose = FALSE)
ranks = c("domain", "phylum", "class", "order", "family", "genus", "species")
taxid = sapply(ids, function(x){
  m = match(ranks, x$rank)
  taxa = x$taxon[m]
  taxa[startsWith(taxa, "unclassified_")] = NA
  return(taxa)
})
taxid = t(taxid)
colnames(taxid) = ranks

#输出为tab格式的文件和csv格式的文件
write.table(taxid,file = file.path(opt$output, paste0(opt$prefix, ".txt")), sep = "\t", fileEncoding = "UTF-8")
write.csv(taxid,file = file.path(opt$output, paste0(opt$prefix, ".csv")), fileEncoding = "UTF-8")

#全部处理完成后，清空工作台
rm(list = ls())
gc()
cat("Work completed and workspace cleared.")
#退出
quit(save = "no", status = 0)
