from app.utils.vector_store import load_vector_store


class SearchService:
    def __init__(self):
        """
        初始化搜索服务
        """
        try:
            self.vector_store = load_vector_store()
        except Exception as e:
            print(f"向量库加载失败: {e}")
            self.vector_store = None
    
    def search(self, query, k=3):
        """
        搜索相关文档
        :param query: 搜索查询
        :param k: 返回结果数量
        :return: 搜索结果列表
        """
        if not self.vector_store:
            return []
        
        # 执行相似度搜索
        results = self.vector_store.similarity_search(query, k=k)
        
        # 处理结果
        search_results = []
        for result in results:
            search_results.append({
                "content": result.page_content,
                "score": result.metadata.get("score", 0.0)
            })
        
        return search_results
    
    def search_with_score(self, query, k=3):
        """
        搜索相关文档并返回相似度分数
        :param query: 搜索查询
        :param k: 返回结果数量
        :return: 带分数的搜索结果列表
        """
        if not self.vector_store:
            return []
        
        # 执行带分数的相似度搜索
        results = self.vector_store.similarity_search_with_score(query, k=k)
        
        # 处理结果
        search_results = []
        for result, score in results:
            search_results.append({
                "content": result.page_content,
                "score": score
            })
        
        return search_results
