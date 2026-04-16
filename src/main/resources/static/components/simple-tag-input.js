/**
 * 简化的标签输入组件（原生 JavaScript 版本）
 * 用于 publish.html
 */
class SimpleTagInput {
    constructor(inputSelector, listSelector, options = {}) {
        this.input = document.querySelector(inputSelector);
        this.tagList = document.querySelector(listSelector);
        this.options = {
            onTagAdd: options.onTagAdd || (() => {}),
            onTagRemove: options.onTagRemove || (() => {})
        };
        
        this.tags = [];
        
        if (!this.input) {
            console.error('SimpleTagInput: 找不到输入框', inputSelector);
            return;
        }
        
        this.init();
    }
    
    init() {
        // 绑定回车事件
        this.input.addEventListener('keypress', (e) => {
            if (e.key === 'Enter') {
                e.preventDefault();
                this.addTagFromInput();
            }
        });
        
        // 渲染已有标签
        this.render();
    }
    
    addTagFromInput() {
        const value = this.input.value.trim();
        if (value) {
            this.addTag(value);
            this.input.value = '';
        }
    }
    
    addTag(tagName) {
        if (!tagName) return;
        
        // 检查是否已存在
        if (this.tags.includes(tagName)) {
            console.log('标签已存在:', tagName);
            return;
        }
        
        // 添加标签
        this.tags.push(tagName);
        this.render();
        
        // 触发回调
        this.options.onTagAdd(tagName);
    }
    
    removeTag(tagName) {
        const index = this.tags.indexOf(tagName);
        if (index > -1) {
            this.tags.splice(index, 1);
            this.render();
            
            // 触发回调
            this.options.onTagRemove(tagName);
        }
    }
    
    render() {
        if (!this.tagList) return;
        
        this.tagList.innerHTML = '';
        
        this.tags.forEach(tagName => {
            const tagEl = document.createElement('span');
            tagEl.className = 'tag-item';
            tagEl.innerHTML = `
                ${tagName}
                <button type="button" class="tag-remove" onclick="tagManager.removeTag('${tagName}')">&times;</button>
            `;
            this.tagList.appendChild(tagEl);
        });
    }
    
    getTags() {
        return this.tags;
    }
    
    clear() {
        this.tags = [];
        this.render();
    }
}

// 导出别名
window.TagInputManager = SimpleTagInput;
