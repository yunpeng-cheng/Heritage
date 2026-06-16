from app.services.qa_service import get_llm


class RecommendService:
    def __init__(self):
        """
        初始化推荐服务
        """
        self.llm = get_llm(temperature=0.7)
    
    def recommend_exhibits(self, user_interest, count=3):
        """
        根据用户兴趣推荐展品
        :param user_interest: 用户兴趣
        :param count: 推荐数量
        :return: 推荐的展品列表
        """
        prompt = f"""
        你是一位非遗文化专家，请根据用户的兴趣，推荐{count}个相关的非遗展品。
        
        用户兴趣：{user_interest}
        
        要求：
        1. 推荐与用户兴趣相关的非遗展品
        2. 每个推荐项包括：展品名称、类别、产地、简要介绍
        3. 推荐内容要多样化，覆盖不同类型的非遗
        4. 语言简洁明了
        """
        
        response = self.llm.invoke(prompt)
        
        # 解析响应
        recommendations = []
        lines = response.content.strip().split('\n')
        current_item = {}
        
        for line in lines:
            if line.startswith('展品名称：'):
                if current_item:
                    recommendations.append(current_item)
                current_item = {'name': line.replace('展品名称：', '').strip()}
            elif line.startswith('类别：'):
                current_item['category'] = line.replace('类别：', '').strip()
            elif line.startswith('产地：'):
                current_item['origin'] = line.replace('产地：', '').strip()
            elif line.startswith('简要介绍：'):
                current_item['description'] = line.replace('简要介绍：', '').strip()
        
        if current_item:
            recommendations.append(current_item)
        
        return recommendations[:count]
    
    def recommend_activities(self, user_interest, count=3):
        """
        根据用户兴趣推荐活动
        :param user_interest: 用户兴趣
        :param count: 推荐数量
        :return: 推荐的活动列表
        """
        prompt = f"""
        你是一位非遗活动策划专家，请根据用户的兴趣，推荐{count}个相关的非遗活动。
        
        用户兴趣：{user_interest}
        
        要求：
        1. 推荐与用户兴趣相关的非遗活动
        2. 每个推荐项包括：活动名称、时间、地点、简要介绍
        3. 推荐内容要多样化，覆盖不同类型的非遗活动
        4. 语言简洁明了
        """
        
        response = self.llm.invoke(prompt)
        
        # 解析响应
        recommendations = []
        lines = response.content.strip().split('\n')
        current_item = {}
        
        for line in lines:
            if line.startswith('活动名称：'):
                if current_item:
                    recommendations.append(current_item)
                current_item = {'name': line.replace('活动名称：', '').strip()}
            elif line.startswith('时间：'):
                current_item['time'] = line.replace('时间：', '').strip()
            elif line.startswith('地点：'):
                current_item['location'] = line.replace('地点：', '').strip()
            elif line.startswith('简要介绍：'):
                current_item['description'] = line.replace('简要介绍：', '').strip()
        
        if current_item:
            recommendations.append(current_item)
        
        return recommendations[:count]
