/**
 * 标签输入组件
 * 支持输入新标签、选择已有标签、动态添加/删除
 * 
 * @usage:
 *   <div id="tagInput"></div>
 *   <input type="hidden" id="tagsValue">
 *   <script>
 *     const tagInput = new TagInput('#tagInput', {
 *       hiddenInput: '#tagsValue',  // 隐藏的 input，存储选中的标签值（JSON 数组）
 *       placeholder: '输入标签名称，回车添加',
 *       maxTags: 10,                // 最多选择的标签数
 *       allowCreate: true,          // 是否允许创建新标签
 *       onChange: function(tags) { console.log(tags); }
 *     });
 *   </script>
 */
class TagInput {
    constructor(selector, options = {}) {
        this.$container = $(selector);
        if (!this.$container.length) {
            console.error('TagInput: 元素不存在', selector);
            return;
        }

        this.options = {
            placeholder: '输入标签名称，回车添加',
            maxTags: 10,
            allowCreate: true,
            hiddenInput: null,
            onChange: null,
            apiUrl: '/tag/api/list',
            searchUrl: '/tag/api/search',
            createUrl: '/tag/api/create',
            ...options
        };

        this.selectedTags = [];
        this.allTags = [];
        
        this.init();
    }

    init() {
        this.render();
        this.loadHotTags();
        this.bindEvents();
    }

    render() {
        const html = `
            <div class="tag-input-container">
                <div class="selected-tags mb-2"></div>
                <div class="input-group">
                    <input type="text" 
                           class="form-control tag-input-field" 
                           placeholder="${this.options.placeholder}"
                           autocomplete="off">
                    <button class="btn btn-outline-primary add-tag-btn" type="button">
                        <i class="glyphicon glyphicon-plus"></i> 添加
                    </button>
                </div>
                <div class="tag-suggestions mt-2"></div>
            </div>
        `;
        
        this.$container.html(html);
        
        // 添加样式
        this.$container.find('.tag-input-container').css({
            'padding': '10px',
            'border': '1px solid #ddd',
            'border-radius': '8px',
            'background': '#fff'
        });
        
        this.$container.find('.selected-tags').css({
            'display': 'flex',
            'flex-wrap': 'wrap',
            'gap': '8px'
        });
        
        this.$container.find('.tag-input-field').css({
            'border-top-right-radius': '0',
            'border-bottom-right-radius': '0'
        });
        
        this.$container.find('.add-tag-btn').css({
            'border-top-left-radius': '0',
            'border-bottom-left-radius': '0'
        });
    }

    async loadHotTags() {
        try {
            const response = await $.ajax({
                url: this.options.apiUrl,
                method: 'GET',
                dataType: 'json'
            });

            if (response.code === 200 && response.data) {
                this.allTags = response.data;
            }
        } catch (error) {
            console.error('加载标签失败:', error);
        }
    }

    bindEvents() {
        const $input = this.$container.find('.tag-input-field');
        const $addBtn = this.$container.find('.add-tag-btn');
        const $suggestions = this.$container.find('.tag-suggestions');

        // 回车添加标签
        $input.on('keypress', (e) => {
            if (e.which === 13) {
                e.preventDefault();
                this.addTag($input.val().trim());
                $input.val('');
            }
        });

        // 点击添加按钮
        $addBtn.on('click', () => {
            this.addTag($input.val().trim());
            $input.val('');
        });

        // 输入时显示建议
        $input.on('input', async (e) => {
            const value = e.target.value.trim();
            
            if (value.length === 0) {
                $suggestions.empty();
                return;
            }

            if (value.length >= 1) {
                await this.showSuggestions(value);
            }
        });

        // 点击建议标签
        $suggestions.on('click', '.suggestion-tag', (e) => {
            e.preventDefault();
            const tagName = $(e.currentTarget).data('name');
            this.addTag(tagName);
            $input.val('');
            $suggestions.empty();
        });

        // 点击外部隐藏建议
        $(document).on('click', (e) => {
            if (!$(e.target).closest('.tag-input-container').length) {
                $suggestions.empty();
            }
        });
    }

    async showSuggestions(keyword) {
        const $suggestions = this.$container.find('.tag-suggestions');
        
        try {
            const response = await $.ajax({
                url: this.options.searchUrl,
                method: 'GET',
                data: { keyword },
                dataType: 'json'
            });

            if (response.code === 200 && response.data && response.data.length > 0) {
                let html = '<div class="suggestions-list">';
                response.data.forEach(tag => {
                    if (!this.selectedTags.includes(tag.name)) {
                        html += `
                            <span class="suggestion-tag" data-name="${tag.name}">
                                ${tag.name} (${tag.usageCount})
                            </span>
                        `;
                    }
                });
                html += '</div>';
                $suggestions.html(html);
                
                // 添加样式
                $suggestions.find('.suggestions-list').css({
                    'display': 'flex',
                    'flex-wrap': 'wrap',
                    'gap': '5px'
                });
                
                $suggestions.find('.suggestion-tag').css({
                    'padding': '4px 10px',
                    'background': '#e6f7ff',
                    'border': '1px solid #91d5ff',
                    'border-radius': '15px',
                    'cursor': 'pointer',
                    'font-size': '12px',
                    'color': '#1890ff',
                    'transition': 'all 0.2s'
                }).hover(
                    function() {
                        $(this).css({
                            'background': '#1890ff',
                            'color': 'white'
                        });
                    },
                    function() {
                        $(this).css({
                            'background': '#e6f7ff',
                            'color': '#1890ff'
                        });
                    }
                );
            } else {
                $suggestions.empty();
            }
        } catch (error) {
            console.error('搜索标签失败:', error);
        }
    }

    addTag(tagName) {
        if (!tagName) {
            this.showError('请输入标签名称');
            return;
        }

        // 检查是否已选择
        if (this.selectedTags.includes(tagName)) {
            this.showError('该标签已添加');
            return;
        }

        // 检查数量限制
        if (this.selectedTags.length >= this.options.maxTags) {
            this.showError(`最多只能添加 ${this.options.maxTags} 个标签`);
            return;
        }

        // 添加标签
        this.selectedTags.push(tagName);
        this.renderSelectedTags();
        this.updateHiddenInput();
        
        // 如果允许创建且标签不存在，则创建
        if (this.options.allowCreate) {
            this.createTagIfNotExists(tagName);
        }

        // 触发回调
        if (typeof this.options.onChange === 'function') {
            this.options.onChange(this.selectedTags);
        }
    }

    removeTag(tagName) {
        this.selectedTags = this.selectedTags.filter(tag => tag !== tagName);
        this.renderSelectedTags();
        this.updateHiddenInput();

        if (typeof this.options.onChange === 'function') {
            this.options.onChange(this.selectedTags);
        }
    }

    renderSelectedTags() {
        const $selectedTags = this.$container.find('.selected-tags');
        
        let html = '';
        this.selectedTags.forEach(tagName => {
            html += `
                <span class="selected-tag-item" data-tag="${tagName}">
                    ${tagName}
                    <button type="button" class="remove-tag-btn" data-tag="${tagName}">&times;</button>
                </span>
            `;
        });
        
        $selectedTags.html(html);
        
        // 添加样式
        $selectedTags.find('.selected-tag-item').css({
            'display': 'inline-flex',
            'align-items': 'center',
            'padding': '6px 12px',
            'background': 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
            'color': 'white',
            'border-radius': '20px',
            'font-size': '14px',
            'gap': '8px',
            'animation': 'tagSlideIn 0.3s ease'
        });
        
        $selectedTags.find('.remove-tag-btn').css({
            'background': 'transparent',
            'border': 'none',
            'color': 'white',
            'font-size': '18px',
            'cursor': 'pointer',
            'padding': '0 4px',
            'line-height': '1'
        }).hover(
            function() {
                $(this).css('color', '#ffcccc');
            },
            function() {
                $(this).css('color', 'white');
            }
        );

        // 绑定删除事件
        this.$container.find('.remove-tag-btn').on('click', (e) => {
            e.stopPropagation();
            const tagName = $(e.currentTarget).data('tag');
            this.removeTag(tagName);
        });
    }

    updateHiddenInput() {
        if (this.options.hiddenInput) {
            $(this.options.hiddenInput).val(JSON.stringify(this.selectedTags));
        }
    }

    async createTagIfNotExists(tagName) {
        // 检查本地是否已存在
        const exists = this.allTags.some(tag => tag.name === tagName);
        if (exists) {
            return;
        }

        try {
            await $.ajax({
                url: this.options.createUrl,
                method: 'POST',
                contentType: 'application/json',
                data: JSON.stringify({ name: tagName }),
                dataType: 'json'
            });
        } catch (error) {
            console.error('创建标签失败:', error);
        }
    }

    showError(message) {
        alert(message);
    }

    getTags() {
        return this.selectedTags;
    }

    setTags(tags) {
        this.selectedTags = tags || [];
        this.renderSelectedTags();
        this.updateHiddenInput();
    }

    clear() {
        this.selectedTags = [];
        this.renderSelectedTags();
        this.updateHiddenInput();
    }
}

// 添加动画 CSS（避免重复）
if (!document.getElementById('tagInputStyle')) {
    const style = document.createElement('style');
    style.id = 'tagInputStyle';
    style.textContent = `
        @keyframes tagSlideIn {
            from {
                opacity: 0;
                transform: translateY(-10px);
            }
            to {
                opacity: 1;
                transform: translateY(0);
            }
        }
    `;
    document.head.appendChild(style);
}

// 导出 TagInputManager 作为 TagInput 的别名（为了兼容旧代码）
window.TagInputManager = TagInput;
