"""
DashScope LLM 包装器
直接使用 dashscope SDK 实现 LangChain 兼容的 LLM
"""

import os
import logging
from typing import Any, List, Dict, Optional, Iterator

from langchain_core.language_models import BaseChatModel
from langchain_core.messages import BaseMessage, AIMessage, HumanMessage, SystemMessage
from langchain_core.outputs import ChatResult, ChatGeneration, Generation
from langchain_core.callbacks import CallbackManagerForLLMRun

import dashscope

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)


class DashScopeLLM(BaseChatModel):
    """
    DashScope LLM 包装器
    """
    
    model_name: str = "qwen-plus"
    temperature: float = 0.3
    max_tokens: int = 2048
    dashscope_api_key: Optional[str] = None
    
    def __init__(self, **kwargs):
        super().__init__(**kwargs)
        if self.dashscope_api_key:
            dashscope.api_key = self.dashscope_api_key
        elif os.getenv("DASHSCOPE_API_KEY"):
            dashscope.api_key = os.getenv("DASHSCOPE_API_KEY")
    
    def predict(self, text: str) -> str:
        """
        预测方法，用于兼容 LangChain 的 predict 接口
        :param text: 输入文本
        :return: 预测结果
        """
        messages = [{"role": "user", "content": text}]
        
        response = dashscope.Generation.call(
            model=self.model_name,
            messages=messages,
            temperature=self.temperature,
            max_tokens=self.max_tokens
        )
        
        if response.status_code == 200:
            output = response['output'] if isinstance(response, dict) else getattr(response, 'output', None)
            
            if output:
                if isinstance(output, dict):
                    if 'text' in output:
                        return output['text']
                    elif 'choices' in output and output['choices']:
                        choice = output['choices'][0]
                        if 'message' in choice and 'content' in choice['message']:
                            return choice['message']['content']
                else:
                    text_attr = getattr(output, 'text', None)
                    if text_attr:
                        return text_attr
        
        raise Exception("无法获取预测结果")
    
    def _generate(
        self,
        messages: List[BaseMessage],
        stop: Optional[List[str]] = None,
        run_manager: Optional[CallbackManagerForLLMRun] = None,
        **kwargs: Any,
    ) -> ChatResult:
        """
        生成响应
        """
        try:
            input_messages = self._convert_messages(messages)
            
            response = dashscope.Generation.call(
                model=self.model_name,
                messages=input_messages,
                temperature=self.temperature,
                max_tokens=self.max_tokens
            )
            
            content = None
            
            if response.status_code == 200:
                output = response['output'] if isinstance(response, dict) else getattr(response, 'output', None)
                
                if output:
                    if isinstance(output, dict):
                        if 'text' in output:
                            content = output['text']
                        elif 'choices' in output and output['choices']:
                            choice = output['choices'][0]
                            if 'message' in choice and 'content' in choice['message']:
                                content = choice['message']['content']
                    else:
                        text_attr = getattr(output, 'text', None)
                        if text_attr:
                            content = text_attr
            
            if content:
                return ChatResult(
                    generations=[
                        ChatGeneration(
                            generation=Generation(text=content),
                            message=AIMessage(content=content)
                        )
                    ]
                )
            
            raise Exception("API 响应中没有有效内容")
        
        except Exception as e:
            logger.error(f"DashScope LLM 调用失败: {e}")
            raise
    
    def _convert_messages(self, messages: List[BaseMessage]) -> List[Dict[str, str]]:
        """
        转换 LangChain 消息格式为 DashScope 格式
        """
        result = []
        for msg in messages:
            if isinstance(msg, HumanMessage):
                result.append({"role": "user", "content": msg.content})
            elif isinstance(msg, AIMessage):
                result.append({"role": "assistant", "content": msg.content})
            elif isinstance(msg, SystemMessage):
                result.append({"role": "system", "content": msg.content})
            else:
                result.append({"role": "user", "content": str(msg)})
        return result
    
    def _stream(
        self,
        messages: List[BaseMessage],
        stop: Optional[List[str]] = None,
        run_manager: Optional[CallbackManagerForLLMRun] = None,
        **kwargs: Any,
    ) -> Iterator[ChatGeneration]:
        """
        流式生成响应
        """
        try:
            input_messages = self._convert_messages(messages)
            
            responses = dashscope.Generation.call(
                model=self.model_name,
                messages=input_messages,
                temperature=self.temperature,
                max_tokens=self.max_tokens,
                stream=True
            )
            
            for response in responses:
                if response.status_code == 200:
                    output = response['output'] if isinstance(response, dict) else getattr(response, 'output', None)
                    
                    if output:
                        content = None
                        if isinstance(output, dict):
                            if 'text' in output:
                                content = output['text']
                        else:
                            text_attr = getattr(output, 'text', None)
                            if text_attr:
                                content = text_attr
                        
                        if content:
                            yield ChatGeneration(
                                generation=Generation(text=content),
                                message=AIMessage(content=content)
                            )
                else:
                    logger.error(f"流式响应错误，状态码: {response.status_code}")
                    break
        
        except Exception as e:
            logger.error(f"DashScope LLM 流式调用失败: {e}")
            raise
    
    @property
    def _llm_type(self) -> str:
        """返回LLM类型"""
        return "dashscope"
    
    @property
    def _identifying_params(self) -> Dict[str, Any]:
        """返回识别参数"""
        return {
            "model_name": self.model_name,
            "temperature": self.temperature,
            "max_tokens": self.max_tokens
        }


def get_dashscope_llm(temperature: float = 0.3) -> DashScopeLLM:
    """
    获取 DashScope LLM 实例
    """
    api_key = os.getenv("DASHSCOPE_API_KEY")
    
    if not api_key or api_key == "your_dashscope_api_key_here":
        logger.warning("DashScope API Key 未配置")
        return None
    
    try:
        llm = DashScopeLLM(
            model_name="qwen-plus",
            temperature=temperature,
            max_tokens=2048,
            dashscope_api_key=api_key
        )
        logger.info("DashScope LLM 初始化成功")
        return llm
    except Exception as e:
        logger.error(f"DashScope LLM 初始化失败: {e}")
        return None