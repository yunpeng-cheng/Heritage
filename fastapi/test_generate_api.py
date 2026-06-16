#!/usr/bin/env python3
"""
测试内容生成API
"""

import requests
import json

base_url = "http://localhost:8000/api/ai"

def test_exhibit_generation():
    print("\n" + "="*60)
    print("测试展品介绍生成 (增强版)")
    print("="*60)
    
    payload = {
        "name": "梅山剪纸",
        "category": "传统美术",
        "level": "国家级",
        "region": "湖南省益阳市",
        "history": "起源于宋代，至今已有800多年历史",
        "craftsmanship": "以剪刀为主要工具，采用阴阳刻结合的技法",
        "cultural_significance": "承载梅山文化和蚩尤信仰，具有重要的民俗学价值",
        "inheritance_status": "已列入国家级非物质文化遗产名录，有多位代表性传承人"
    }
    
    try:
        response = requests.post(f"{base_url}/generate/exhibit/enhanced", json=payload)
        response.encoding = 'utf-8'
        
        if response.status_code == 200:
            result = response.json()
            if result.get('success'):
                print(f"生成成功！")
                print(f"字数: {result.get('word_count')}")
                print(f"内容:\n{result.get('content')[:500]}...")
            else:
                print(f"失败: {result.get('message')}")
        else:
            print(f"请求失败，状态码: {response.status_code}")
    except Exception as e:
        print(f"请求异常: {e}")

def test_news_generation():
    print("\n" + "="*60)
    print("测试资讯文章生成 (增强版)")
    print("="*60)
    
    payload = {
        "topic": "非遗数字化传承新趋势",
        "keywords": "非遗,数字化,传承,创新",
        "angle": "探讨数字技术如何助力非遗传承与创新",
        "background": "随着数字时代的到来，越来越多的非遗项目开始拥抱数字化技术，通过VR、AR、数字展览等方式让更多人了解和体验非遗文化。"
    }
    
    try:
        response = requests.post(f"{base_url}/generate/news/enhanced", json=payload)
        response.encoding = 'utf-8'
        
        if response.status_code == 200:
            result = response.json()
            if result.get('success'):
                print(f"生成成功！")
                print(f"字数: {result.get('word_count')}")
                print(f"内容:\n{result.get('content')[:500]}...")
            else:
                print(f"失败: {result.get('message')}")
        else:
            print(f"请求失败，状态码: {response.status_code}")
    except Exception as e:
        print(f"请求异常: {e}")

def test_activity_generation():
    print("\n" + "="*60)
    print("测试活动文案生成 (增强版)")
    print("="*60)
    
    payload = {
        "name": "非遗文化节",
        "theme": "传承经典，创新未来",
        "time": "2024年6月1日-6月7日",
        "location": "湖南省非物质文化遗产展示中心",
        "content": "非遗技艺展示、传承人现场演示、非遗手作体验、传统美食品尝",
        "highlights": "百位非遗传承人齐聚、沉浸式非遗体验、亲子互动活动",
        "participation": "免费入场，部分体验活动需提前预约，关注公众号即可预约"
    }
    
    try:
        response = requests.post(f"{base_url}/generate/activity/enhanced", json=payload)
        response.encoding = 'utf-8'
        
        if response.status_code == 200:
            result = response.json()
            if result.get('success'):
                print(f"生成成功！")
                print(f"字数: {result.get('word_count')}")
                print(f"内容:\n{result.get('content')[:500]}...")
            else:
                print(f"失败: {result.get('message')}")
        else:
            print(f"请求失败，状态码: {response.status_code}")
    except Exception as e:
        print(f"请求异常: {e}")

if __name__ == "__main__":
    print("开始测试AI内容生成API...")
    
    test_exhibit_generation()
    test_news_generation()
    test_activity_generation()
    
    print("\n测试完成！")