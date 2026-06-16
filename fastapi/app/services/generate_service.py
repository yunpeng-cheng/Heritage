from app.services.qa_service import get_llm
from app.utils.prompt_templates import (
    EXHIBIT_PROMPT, 
    ACTIVITY_PROMPT, 
    NEWS_PROMPT,
    EXHIBIT_PROMPT_ENHANCED,
    ACTIVITY_PROMPT_ENHANCED,
    NEWS_PROMPT_ENHANCED
)


class GenerateService:
    def __init__(self):
        """
        初始化内容生成服务
        """
        self.llm = get_llm(temperature=0.7)
    
    def generate_exhibit_intro(self, name, category, origin, history, craftsmanship):
        """
        生成展品介绍（基础版）
        :param name: 展品名称
        :param category: 类别
        :param origin: 产地
        :param history: 历史
        :param craftsmanship: 工艺
        :return: 生成的介绍文本
        """
        prompt = EXHIBIT_PROMPT.format(
            name=name,
            category=category,
            origin=origin,
            history=history,
            craftsmanship=craftsmanship
        )
        response = self.llm.invoke(prompt)
        return response.content
    
    def generate_activity_copy(self, name, time, location, content, features):
        """
        生成活动文案（基础版）
        :param name: 活动名称
        :param time: 时间
        :param location: 地点
        :param content: 内容
        :param features: 特色
        :return: 生成的文案文本
        """
        prompt = ACTIVITY_PROMPT.format(
            name=name,
            time=time,
            location=location,
            content=content,
            features=features
        )
        response = self.llm.invoke(prompt)
        return response.content
    
    def generate_news_article(self, title, keywords, content, background):
        """
        生成资讯文章（基础版）
        :param title: 标题
        :param keywords: 关键词
        :param content: 核心内容
        :param background: 背景信息
        :return: 生成的资讯文章
        """
        prompt = NEWS_PROMPT.format(
            title=title,
            keywords=keywords,
            content=content,
            background=background
        )
        response = self.llm.invoke(prompt)
        return response.content
    
    def generate_exhibit_intro_enhanced(self, name, category, level, region, history, craftsmanship, cultural_significance, inheritance_status):
        """
        生成展品介绍（增强版）
        :param name: 展品名称
        :param category: 类别
        :param level: 级别（国家级/省级/市级）
        :param region: 所属地区
        :param history: 历史渊源
        :param craftsmanship: 工艺特点
        :param cultural_significance: 文化内涵
        :param inheritance_status: 传承现状
        :return: 生成的介绍文本
        """
        prompt = EXHIBIT_PROMPT_ENHANCED.format(
            name=name,
            category=category,
            level=level,
            region=region,
            history=history,
            craftsmanship=craftsmanship,
            cultural_significance=cultural_significance,
            inheritance_status=inheritance_status
        )
        response = self.llm.invoke(prompt)
        return response.content
    
    def generate_activity_copy_enhanced(self, name, theme, time, location, content, highlights, participation):
        """
        生成活动文案（增强版）
        :param name: 活动名称
        :param theme: 活动主题
        :param time: 活动时间
        :param location: 活动地点
        :param content: 活动内容
        :param highlights: 亮点特色
        :param participation: 参与方式
        :return: 生成的文案文本
        """
        prompt = ACTIVITY_PROMPT_ENHANCED.format(
            name=name,
            theme=theme,
            time=time,
            location=location,
            content=content,
            highlights=highlights,
            participation=participation
        )
        response = self.llm.invoke(prompt)
        return response.content
    
    def generate_news_article_enhanced(self, topic, keywords, angle, background):
        """
        生成资讯文章（增强版）
        :param topic: 主题
        :param keywords: 关键词
        :param angle: 新闻角度
        :param background: 相关背景
        :return: 生成的资讯文章
        """
        prompt = NEWS_PROMPT_ENHANCED.format(
            topic=topic,
            keywords=keywords,
            angle=angle,
            background=background
        )
        response = self.llm.invoke(prompt)
        return response.content
