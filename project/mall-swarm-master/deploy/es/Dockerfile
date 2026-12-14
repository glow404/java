# 把 IK 中文分词器直接烘进镜像，避免容器重建后又得手工 docker cp
FROM elasticsearch:7.17.3

COPY ik /usr/share/elasticsearch/plugins/ik
